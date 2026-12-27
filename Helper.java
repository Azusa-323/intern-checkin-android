package cn.local.intern;
import android.accessibilityservice.*;
import android.view.accessibility.*;
import android.app.*;
import android.content.*;
import android.os.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import static cn.local.intern.Wake.*;
public class Helper extends AccessibilityService {
 static Helper live;
 final Handler timer=new Handler(Looper.getMainLooper());
 void arm(long target){
 timer.removeCallbacksAndMessages(null);
 if(target>0)timer.postDelayed(()->{
 if(live==this)Wake.fire(this,"服务计时器");
 },Math.max(100,target-now()+150));
 }
 static final String WE="com.tencent.wework";
 Handler h=new Handler(Looper.getMainLooper());
 boolean warned,busy,sim,manual,verified,shot; int stage,run; long since,deadline,lastShot;
 String date;
 LinearLayout overlay;
 SharedPreferences a;
 HashMap<String,AccessibilityNodeInfo> nodes=new HashMap<>();
 Map<String,Rect> visual=new HashMap<>();
 StringBuilder page;
 final Handler unlockHandler=new Handler(Looper.getMainLooper());
 boolean asking;
 void checkUnlock(int tries){
 unlockHandler.removeCallbacksAndMessages(null);
 if(live!=this||busy||target(this)<=0||target(this)>now())return;
 if(locked()&&tries>0){unlockHandler.postDelayed(()->checkUnlock(tries-1),250);return;}
 Wake.fire(this,"解锁检查");
 }
 BroadcastReceiver unlocked=new BroadcastReceiver(){public void onReceive(Context c,Intent i){
 if(Intent.ACTION_SCREEN_OFF.equals(i.getAction())){
 unlockHandler.removeCallbacksAndMessages(null);
 if(asking){clear();schedule(Helper.this);}
 else if(busy&&!sim&&!manual&&stage==-1){
 clear();a.edit().remove("later").apply();hold(Helper.this,target(Helper.this));schedule(Helper.this);
 }
 return;
 }
 checkUnlock(8);
 }};
 protected void onServiceConnected(){
 if(live!=this){
 IntentFilter f=new IntentFilter(Intent.ACTION_USER_PRESENT);
 f.addAction(Intent.ACTION_SCREEN_ON);f.addAction(Intent.ACTION_SCREEN_OFF);
 registerReceiver(unlocked,f);
 }
 live=this;a=p(this);log(this,"无障碍服务已连接");
 if(target(this)>0&&now()>=target(this))checkUnlock(2);else schedule(this);
 }
 public void onDestroy(){unlockHandler.removeCallbacksAndMessages(null);timer.removeCallbacksAndMessages(null);if(live==this){unregisterReceiver(unlocked);live=null;}clear();super.onDestroy();}
 public void onInterrupt(){if(busy&&!asking)stop("服务中断");}
 boolean locked(){return screenLocked(this);}
 void ask(boolean test,long expected,long end){
 if(busy||locked())return;
 busy=true;asking=true;sim=test;manual=false;stage=-2;
 boolean night=Ui.dark(this);
 int inset=Ui.dp(this,12),pad=Ui.dp(this,20);
 overlay=new LinearLayout(this);
 overlay.setPadding(inset,inset,inset,inset);
 overlay.setClipToPadding(false);
 ScrollView panel=new ScrollView(this);
 panel.setBackground(Ui.round(this,night?0xff192737:Color.WHITE,24));
 panel.setClipToOutline(true);
 panel.setElevation(Ui.dp(this,6));
 overlay.addView(panel,-1,-2);
 LinearLayout card=new LinearLayout(this);
 card.setOrientation(LinearLayout.VERTICAL);
 card.setPadding(pad,Ui.dp(this,24),pad,pad);
 panel.addView(card,-1,-2);
 TextView title=new TextView(this);
 title.setText(test?"模拟测试时间到了":"打卡时间到了");
 title.setTypeface(Typeface.DEFAULT_BOLD);
 title.setTextSize(21);title.setGravity(Gravity.CENTER);
 title.setTextColor(night?0xffedf3ff:0xff162f51);
 card.addView(title,-1,-2);
 TextView detail=new TextView(this);
 detail.setText(test?"只检查页面和定位，不会提交打卡。":"确认后将打开企业微信，尝试提交真实打卡。");
 detail.setTextColor(night?0xffc0cde1:0xff415673);
 detail.setLineSpacing(Ui.dp(this,2),1f);
 detail.setTextSize(15);detail.setGravity(Gravity.CENTER);
 detail.setPadding(0,Ui.dp(this,8),0,pad);
 card.addView(detail,-1,-2);
 LinearLayout secondary=new LinearLayout(this);
 boolean stack=getResources().getConfiguration().fontScale>1.25f||
   getResources().getConfiguration().screenWidthDp<340;
 if(stack)secondary.setOrientation(LinearLayout.VERTICAL);
 for(String label:test?new String[]{"确认模拟","取消"}:new String[]{"确认运行","推迟"+a.getInt("retry",10)+"分钟","今天跳过"}){
 boolean primary=label.startsWith("确认");
 Button b=Ui.button(this,label,primary);
 if(primary)card.addView(b,-1,-2);
 else{
  b.setTextSize(15);
  b.setPadding(Ui.dp(this,4),Ui.dp(this,8),Ui.dp(this,4),Ui.dp(this,8));
  LinearLayout.LayoutParams item=stack?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,1);
  item.topMargin=Ui.dp(this,10);
  if(!stack&&secondary.getChildCount()>0)item.setMarginStart(Ui.dp(this,10));
  secondary.addView(b,item);
 }
 b.setOnClickListener(v->{
 if(!asking)return;
 if(locked()||target(this)!=expected||now()<expected||now()>=end||test==a.getBoolean("enabled",false)){clear();schedule(this);return;}
 clear();a.edit().remove("hold").remove("probe").apply();
 if(label.startsWith("确认")){
 log(this,test?"已确认模拟":"已确认执行");begin(test,false,true);
 if(!test&&due(this))delay(this);
 }else{
 if(label.startsWith("今天"))mark(this,"已跳过");
 if(label.startsWith("推迟"))delay(this);
 log(this,label);
 }
 schedule(this);
 });
 }
 card.addView(secondary,-1,-2);
 int width=Math.min(Ui.dp(this,400),getResources().getDisplayMetrics().widthPixels-Ui.dp(this,16));
 WindowManager.LayoutParams lp=new WindowManager.LayoutParams(width,-2,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
 lp.gravity=Gravity.CENTER;
 try{getSystemService(WindowManager.class).addView(overlay,lp);}catch(Exception e){clear();tell(this,"确认窗口未显示，请检查无障碍");return;}
 log(this,"已弹窗，等待确认");
 h.post(new Runnable(){public void run(){
 if(!asking)return;
 if(locked()||now()>=end||target(Helper.this)!=expected||now()<expected||test==a.getBoolean("enabled",false)){
 clear();if(now()>=end)Wake.fire(Helper.this,"截止检查");else schedule(Helper.this);return;
 }
 h.postDelayed(this,500);
 }});
 }
 void clear(){asking=false;busy=false;run++;h.removeCallbacksAndMessages(null);if(overlay!=null){try{getSystemService(WindowManager.class).removeView(overlay);}catch(Exception e){}overlay=null;}nodes.clear();visual.clear();page=null;}
 void stop(String s){
 if(!busy)return;
 if(!sim&&state(this).equals("待核实"))s="提交结果待核实，请查看打卡明细，今日暂停自动提交";
 clear();if(!sim&&state(this).isEmpty())delay(this);else schedule(this);tell(this,(sim?"模拟 · ":"")+s);
 }
 void begin(boolean test,boolean immediate){begin(test,immediate,false);} void begin(boolean test,boolean immediate,boolean confirmed){
 if(busy)return;
 if(!test&&!immediate&&!plannedToday(this))return;
 if(!test&&(!state(this).isEmpty()||now()>=time(this,"end",1260))){Toast.makeText(this,"今日已暂停、已完成或已截止",0).show();return;}
 if(locked()){a.edit().putBoolean("locked",true).apply();delay(this);return;}
 busy=true;warned=false;sim=test;manual=immediate;date=day();stage=-1;verified=date.equals(a.getString("checked",""));shot=false;run++;
 if(test||confirmed){launch();return;} log(this,"开始倒计时 "+a.getInt("count",10)+" 秒");
 overlay=new LinearLayout(this);overlay.setOrientation(1);overlay.setPadding(20,24,20,24);overlay.setBackgroundColor(0xff173b74);
 TextView t=new TextView(this);t.setTextColor(Color.WHITE);t.setTextSize(18);t.setGravity(17);overlay.addView(t);
 LinearLayout row=new LinearLayout(this);overlay.addView(row);
 for(String s:new String[]{"立即执行","推迟"+a.getInt("retry",10)+"分钟","今天跳过"}){
 Button b=Ui.choice(row,s);
 b.setOnClickListener(v->{if(s.startsWith("立即"))launch();else{if(s.startsWith("今天"))mark(this,"已跳过");stop(s);}});
 }
 WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-1,-2,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);lp.gravity=Gravity.TOP;
 try{getSystemService(WindowManager.class).addView(overlay,lp);}catch(Exception e){stop("无法显示倒计时");return;}
 deadline=now()+a.getInt("count",10)*1000L;
 h.post(new Runnable(){public void run(){if(locked()){if(!manual){clear();a.edit().remove("later").apply();hold(Helper.this,target(Helper.this));schedule(Helper.this);}else stop("已锁屏");return;}if(now()>=deadline){launch();return;}t.setText("实习打卡 · "+((deadline-now()+999)/1000)+" 秒后执行");h.postDelayed(this,250);}});
 }
 void launch(){
 if(!manual&&!sim&&!plannedToday(this)){clear();schedule(this);return;}
 h.removeCallbacksAndMessages(null);
 if(overlay!=null){getSystemService(WindowManager.class).removeView(overlay);overlay=null;}
 try{Intent i=getPackageManager().getLaunchIntentForPackage(WE);if(i==null){stop("未找到企业微信");return;}
 log(this,"请求打开企业微信");startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));deadline=now()+60000;next(0,1200);
 }catch(Exception e){stop("无法启动企业微信，请检查后台弹出权限");}
 }
 void next(int s,int ms){stage=s;since=now();visual.clear();later(ms);}
 void later(int ms){h.postDelayed(this::step,ms);}
 public void onAccessibilityEvent(AccessibilityEvent e){
 if(busy&&stage==7&&WE.contentEquals(String.valueOf(e.getPackageName()))&&e.getText().contains("打卡成功"))success();
 }
 void success(){mark(this,"成功 "+java.time.LocalTime.now().withNano(0));stop("打卡成功");}
 void scan(AccessibilityNodeInfo n,int depth){
 if(n==null||depth>36||page.length()>16000)return;
 if(stage==0&&n.isScrollable()&&!nodes.containsKey("工作台")&&n.getClassName()!=null&&n.getClassName().toString().contains("RecyclerView"))return;
 if(n.isVisibleToUser()&&!n.isPassword())for(CharSequence c:new CharSequence[]{n.getText(),n.getContentDescription()})if(c!=null){
 String s=c.toString().replaceAll("\\s+","");if(s.isEmpty())continue;page.append(s).append('|');nodes.put(s,n);
 }
 for(int j=0;j<n.getChildCount();j++)scan(n.getChild(j),depth+1);
 }
 boolean has(String s){return page.indexOf(s)>=0||visual.containsKey(s);}
 boolean tap(String key){
 AccessibilityNodeInfo n=nodes.get(key);Rect r=new Rect();
 if(n!=null){n.getBoundsInScreen(r);
 if(key.equals("打卡")&&r.centerY()<getResources().getDisplayMetrics().heightPixels*.78)return false;
 if(key.equals("点击打卡")&&(r.isEmpty()||!n.isEnabled()))return false;
 for(int j=0;j<4&&n!=null;j++,n=n.getParent())if(n.isClickable()&&n.isEnabled()&&n.performAction(AccessibilityNodeInfo.ACTION_CLICK))return true;
 }else if(visual.containsKey(key))r=visual.get(key);else return false;
 if(key.equals("打卡")&&r.centerY()<getResources().getDisplayMetrics().heightPixels*.78)return false;
 if(r.isEmpty()||r.height()>getResources().getDisplayMetrics().heightPixels/3)return false;
 Path path=new Path();path.moveTo(r.centerX(),r.centerY());return dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path,0,80)).build(),null,null);
 }
 void waitFor(String reason){
 if(now()-since>11000){if(stage==4&&!sim){mark(this,"需核对");}stop(reason);return;}
 if(a.getBoolean("ocr",false)&&stage>=1&&stage!=4&&!shot&&now()-since>850&&now()-lastShot>750){
 int id=run,step=stage;lastShot=now();shot=true;
 try{takeScreenshot(0,getMainExecutor(),new TakeScreenshotCallback(){
 public void onFailure(int code){if(id==run)shot=false;}
 public void onSuccess(ScreenshotResult sr){
 android.hardware.HardwareBuffer buf=sr.getHardwareBuffer();
 try{if(id!=run||stage!=step)return;Bitmap raw=Bitmap.wrapHardwareBuffer(buf,sr.getColorSpace());if(raw==null)return;
 Bitmap copy=raw.copy(Bitmap.Config.ARGB_8888,false);raw.recycle();
 new Thread(()->{Map<String,Rect> hits=Reader.read(copy);copy.recycle();h.post(()->{if(id==run&&stage==step)visual=hits;if(id==run)shot=false;});}).start();
 }finally{buf.close();if(id==run&&stage!=step)shot=false;}
 }});}catch(Exception ex){shot=false;}
 }
 later(350);
 }
 void step(){
 if(!busy)return;
 try{
 if(locked()||!date.equals(day())||now()>deadline||(!sim&&stage!=7&&(now()>=time(this,"end",1260)||(!manual&&!plannedToday(this))))){stop("任务停止，请检查时间与屏幕状态");return;}
 AccessibilityNodeInfo root=getRootInActiveWindow();
 if(root==null||!WE.equals(String.valueOf(root.getPackageName()))){if(stage==0&&now()-since<20000){if(now()-since>4500&&now()-since<5050&&!warned){warned=true;tell(this,(sim?"模拟 · ":"")+"请在15秒内打开企业微信，助手将继续检查");}later(450);return;}stop(root==null?"无障碍未读取到窗口，请检查服务":"企业微信未到前台，请检查后台弹出权限");return;}
 nodes.clear();page=new StringBuilder();scan(root,0);
 if(stage==7){if(has("打卡成功"))success();else waitFor("未见成功提示");return;}
 if(has("登录已过期")||has("重新登录")||nodes.containsKey("登录")){stop("请登录企业微信");return;}
 if(stage==4){
 if(has("今日已打卡")||has("今天已打卡")||page.toString().matches(".*"+day()+"[^|]{0,30}(正常打卡|打卡成功).*")){if(!sim)mark(this,"成功 · 明细");stop("明细显示今天已打卡");return;}
 if(has("今日暂无打卡记录")||has("今日未打卡")||has("今天未打卡")){verified=true;performGlobalAction(GLOBAL_ACTION_BACK);next(5,1100);return;}
 waitFor("明细无法判定，请在助手中核对今日状态");return;
 }
 boolean screen=has("点击刷新位置")&&has("本周打卡进度")&&has("点击打卡");
 if(!screen){
 if(stage==0&&tap("工作台")){next(1,1300);return;}
 if(stage<=1&&tap("学生实习")){next(2,1800);return;}
 if(stage<=2&&has("周志")&&has("首页")&&!has("点击刷新位置")&&tap("打卡")){next(3,1200);return;}
 waitFor("页面识别失败，请检查学生实习入口");return;
 }
 if(has("打卡成功")||has("今日已打卡")){if(!sim)mark(this,"成功 · 页面");stop("页面已有成功提示，未点击");return;}
 if(!verified&&!sim){
 if(has("今日未打卡")||has("今日暂无打卡记录"))verified=true;
 else if(tap("打卡明细")||tap("点击查看打卡明细")){next(4,1200);return;}
 else {if(now()-since>6000){mark(this,"需核对");stop("请核对今日明细，在助手中确认后再执行");}else waitFor("未找到打卡明细");return;}
 }
 if(stage!=6){if(tap("点击刷新位置"))next(6,2800);else waitFor("无法刷新定位");return;}
 if(!nodes.containsKey("点击打卡")){waitFor("未识别到可操作的打卡控件");return;}
 if(!Policy.normal(page.toString())){waitFor("定位未确认正常，稍后重试");return;}
 if(sim){stop("定位与页面匹配，未提交。正式执行另需核对今日记录");return;}
 if(!state(this).isEmpty()||!verified||!nodes.containsKey("点击打卡")){waitFor("无法验证打卡控件，请手动核对");return;}
 if(!a.edit().putString(day(),"待核实").remove("checked").commit()){stop("记录保存失败");return;}
 if(tap("点击打卡"))next(7,200);else stop("点击未确认");
 }catch(Exception ex){stop("页面处理异常，请核对");}
 }
}
