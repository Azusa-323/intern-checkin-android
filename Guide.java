package cn.local.intern;
import android.app.*;
import android.content.*;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import static cn.local.intern.GuideFlow.*;

public class Guide extends Activity {
 static final int REQUEST=1709;
 static final String PLAN_ONLY="planOnly";
 boolean planOnly;
 SharedPreferences prefs;int page;boolean night;
 LinearLayout body;ScrollView screen;
 TextView badge;TextView[] rows;
 Button open,next;
 Handler handler=new Handler(Looper.getMainLooper());
 Runnable poll=new Runnable(){public void run(){refresh();handler.postDelayed(this,1000);}};
 int dp(int n){return Ui.dp(this,n);}
 int ink(){return night?0xffeff5ff:0xff152943;}
 int muted(){return night?0xffc0cde1:0xff415673;}
 int blue(){return night?0xff98c2ff:0xff1655b5;}
 void add(LinearLayout host,View v,int gap){
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(gap);host.addView(v,lp);
 }
 TextView line(LinearLayout host,String s,int size,int color,int gap){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setLineSpacing(dp(3),1f);
  if(size>18)t.setTypeface(Typeface.DEFAULT_BOLD);add(host,t,gap);return t;
 }
 Button btn(String s,boolean primary,Runnable click){
  Button b=Ui.button(this,s,primary);b.setOnClickListener(v->click.run());add(body,b,12);return b;
 }
 public void onCreate(Bundle saved){
  super.onCreate(saved);if(getActionBar()!=null)getActionBar().hide();
  night=Ui.dark(this);prefs=Wake.p(this);planOnly=getIntent().getBooleanExtra(PLAN_ONLY,false);
  page=planOnly?PLAN:step(prefs.getInt("introPage",0));
  screen=new ScrollView(this);screen.setBackgroundColor(night?0xff101925:0xfff3f6fc);
  screen.setOnApplyWindowInsetsListener((v,in)->{android.graphics.Insets p=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(p.left,p.top,p.right,p.bottom);return in;});
  body=new LinearLayout(this);body.setOrientation(1);body.setPadding(dp(22),dp(22),dp(22),dp(36));screen.addView(body);setContentView(screen);
  showPage();
 }
 protected void onResume(){super.onResume();handler.removeCallbacks(poll);poll.run();}
 protected void onPause(){handler.removeCallbacks(poll);super.onPause();}
 public void onRequestPermissionsResult(int code,String[] keys,int[] result){super.onRequestPermissionsResult(code,keys,result);refresh();}
 void move(int requested){page=step(requested);prefs.edit().putInt("introPage",page).apply();showPage();}
 void complete(){
  SharedPreferences.Editor edit=prefs.edit().putBoolean("introDone",true).remove("introPage");
  if(!prefs.contains("enabled"))edit.putBoolean("enabled",true);
  edit.apply();Wake.schedule(this);finish();
 }
 void showPage(){
  body.removeAllViews();badge=null;rows=null;open=null;next=null;
  line(body,"实习打卡助手    /    使用教程      "+(page+1)+" / "+PAGES,14,blue(),4);
  LinearLayout bar=new LinearLayout(this);add(body,bar,13);
  for(int i=0;i<PAGES;i++){
   View segment=new View(this);segment.setBackground(Ui.round(this,i<=page?blue():night?0xff334963:0xffd6e0ef,4));
   LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(5),1);p.setMarginEnd(dp(5));bar.addView(segment,p);
  }
  String[] titles={"先连接无障碍服务","接收任务提醒","让任务按时启动","检查小米后台设置","试一次模拟打卡","设置每日计划"};
  String[] tips={"助手需要读取企业微信的页面文字并模拟点击。只在信任此应用时授权，之后可以随时在系统设置中关闭。",
  "开启后能收到打卡结果、登录失效和需要核对记录的提醒。微信推送是可选项，可稍后在主页配置。",
  "允许精确闹钟可减少定时延迟。到点时如果手机还锁着，会等你解锁并确认后再运行。",
  "这些选项由手机系统管理。请在应用信息或系统设置中逐项检查，菜单名称可能随系统版本变化。",
  "先登录企业微信，确认能打开「工作台 → 学生实习 → 打卡」。定位权限由企业微信申请。模拟只检查页面和定位，不会点击提交。",
  "以周一至周五、每天 08:30 开始为例。下面的示例不会改动你的设置。"};
  line(body,titles[page],26,ink(),25);line(body,tips[page],16,muted(),10);
  if(!prefs.contains("enabled"))line(body,"完成或跳过教程后，默认每天 08:30–21:00 自动真实打卡。可在主页「每日计划」修改。",14,night?0xffffc983:0xff924400,10);
  if(page!=PLAN&&prefs.getBoolean("enabled",false))line(body,"原有自动计划仍在运行。测试前请先到主页关闭自动执行并保存。",14,night?0xffffc983:0xff924400,10);
  LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(17),dp(14),dp(17),dp(18));
  card.setBackground(Ui.round(this,night?0xff1b2a3c:0xffffffff,18));add(body,card,18);
  if(page<4){
   badge=line(card,"",16,blue(),0);
   String[][] instructions={{"进入「已下载的应用」或「已安装的服务」。","选择「实习打卡助手」，阅读系统提示后开启服务。","返回这里，检查是否显示「已连接」。"},
    {"点下方按钮，在系统提示中选择「允许」。","如果打开了通知设置，请开启应用通知及「任务状态」分类。"},
    {"在「闹钟和提醒」中找到实习打卡助手。","打开允许开关，再返回本页。"},
    {"在自启动管理中允许助手后台自启动。","在其他权限中允许后台弹出界面。","省电策略选择「无限制」，再返回手动确认。"}};
   if(page==2&&Build.VERSION.SDK_INT<31)line(card,"此系统无需单独授权精确闹钟。",15,ink(),12);
   else {int i=0;for(String s:instructions[page])line(card,(++i)+"   "+s,15,ink(),12);}
   if(page==3){
    CheckBox cb=new CheckBox(this);cb.setText("我已核对上述设置");cb.setChecked(prefs.getBoolean("miChecked",false));cb.setMinHeight(dp(48));
    cb.setOnCheckedChangeListener((v,on)->{prefs.edit().putBoolean("miChecked",on).apply();refresh();});add(card,cb,8);
   }
   if(page!=2||Build.VERSION.SDK_INT>=31)open=btn(new String[]{"打开无障碍设置","设置通知权限","打开闹钟权限","打开应用信息"}[page],true,this::settings);
   next=btn("下一步",false,()->move(page+1));
  }else if(page==4){
   rows=new TextView[4];for(int i=0;i<4;i++){final int k=i;rows[i]=line(card,"",15,blue(),0);rows[i].setGravity(Gravity.CENTER_VERTICAL);rows[i].setMinimumHeight(dp(48));rows[i].setOnClickListener(v->move(k));}
   line(body,"点上方任一项可返回检查。模拟结束后请返回教程。点「下一步」学习如何设置每日计划。",15,muted(),16);
   btn("开始模拟 · 不提交",true,()->{
    if(prefs.getBoolean("enabled",false)){Toast.makeText(this,"请先回主页关闭自动执行并保存",1).show();return;}
    if(Helper.live==null){move(0);return;}
    if(Helper.live.busy){Toast.makeText(this,"已有任务正在运行",0).show();return;}
    Helper.live.begin(true,true);
   });
   btn("下一步 · 设置每日计划",false,()->move(PLAN));
  }else{
   String[][] steps={
    {"1  展开每日计划","点下方「去设置每日计划」，助手会展开主页第一组。平时也可以直接点主页的「每日计划」。"},
    {"2  打开自动打卡","确认「自动执行真实打卡」已打开。只想试用时，先关闭开关并保存，再到「手动打卡与模拟」点「模拟测试 · 不提交」。"},
    {"3  勾选上班日","点「周一至周五」，确认周六、周日没有勾。周六也上班就单独勾上周六。自动打卡至少要选一天。"},
    {"4  填写时间","开始填 08:30，截止填 21:00。用 24 小时制，开始要早于截止。截止时间是当天停止重试的时间，不会再打一次卡。"},
    {"5  设置等待时间","「重试与推迟间隔」填 10，表示等 10 分钟再试。「倒计时」填 10，表示亮屏到点后等 10 秒再执行。锁屏时需解锁并确认。"},
    {"6  保存并检查","点「保存每日计划」。看到「每日计划已保存」后，回到页面顶部，核对「自动打卡已开」、周一至周五、08:30–21:00 和「下次检查」。"}
   };
   for(int i=0;i<steps.length;i++){
    line(card,steps[i][0],17,blue(),i==0?0:18).setTypeface(Typeface.DEFAULT_BOLD);
    line(card,steps[i][1],15,ink(),5);
   }
   line(body,"如果现在就在打卡时段内，开启后可能很快开始倒计时。要暂停自动打卡，请关掉开关并再次保存。",15,night?0xffffc983:0xff924400,14);
   if(!planOnly&&!prefs.contains("enabled"))line(body,"首次点「去设置每日计划」也会完成教程并启用默认计划。",14,muted(),10);
   btn("去设置每日计划",true,()->{
    setResult(RESULT_OK);
    if(planOnly)finish();else complete();
   });
   if(!planOnly)btn("完成，进入主页",false,this::complete);
  }
  if(!planOnly&&page>0)btn("上一步",false,()->move(page-1));
  if(page<PLAN)btn("暂时跳过，进入主页",false,this::complete);
  line(body,"可从主页「权限与教程」再次打开。",13,muted(),16);
  refresh();screen.post(()->screen.scrollTo(0,0));
 }
 void refresh(){
  if(page==PLAN)return;
  boolean service=Helper.live!=null,notify=Ui.notifications(this),exact=Wake.precise(this),manual=prefs.getBoolean("miChecked",false);
  boolean[] ready={service,notify,exact,manual};
  if(page<4){
   String msg=state(page,service,notify,exact,manual);
   if(!badge.getText().toString().equals(msg))badge.setText(msg);
   badge.setTextColor(ready[page]?(night?0xff80dfbd:0xff087351):(night?0xffffca83:0xff934909));
   String s=ready[page]?"下一步":"稍后设置，下一步";if(!s.contentEquals(next.getText()))next.setText(s);
  }else for(int i=0;i<4;i++){
   String s=names[i]+"     "+state(i,service,notify,exact,manual)+"   ›";
   if(!s.contentEquals(rows[i].getText()))rows[i].setText(s);
  }
 }
 void settings(){
  if(page==1){Ui.notificationSettings(this);return;}
  String action=page==0?Settings.ACTION_ACCESSIBILITY_SETTINGS:page==2?Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM:Settings.ACTION_APPLICATION_DETAILS_SETTINGS;
  Intent i=new Intent(action);if(page!=0)i.setData(Uri.parse("package:"+getPackageName()));
  try{startActivity(i);}catch(Exception e){Toast.makeText(this,"请在系统设置中搜索「"+names[page]+"」",1).show();}
 }
}