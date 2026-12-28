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
  if(page!=PLAN&&!prefs.getBoolean(PLAN_SEEN,false)){move(PLAN);return;}
  if(page==PLAN)prefs.edit().putBoolean(PLAN_SEEN,true).apply();
  if(planOnly){finish();return;}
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
  "下面是练习区。可以放心点选和保存，练习不会修改真实计划或提交打卡。"};
  line(body,titles[page],26,ink(),25);line(body,tips[page],16,muted(),10);
  if(!prefs.contains("enabled"))line(body,"完成新手教程后，默认在 08:30–21:00 自动真实打卡，每周成功 2 次后跳过其余日期。可在主页「每日计划」修改。",14,night?0xffffc983:0xff924400,10);
  if(page!=PLAN&&prefs.getBoolean("enabled",false))line(body,"原有自动计划仍在运行。测试前请先到主页关闭自动执行并保存。",14,night?0xffffc983:0xff924400,10);
  LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(17),dp(14),dp(17),dp(18));
  card.setBackground(Ui.round(this,night?0xff1b2a3c:0xffffffff,18));add(body,card,18);
  if(page<4){
   badge=line(card,"",16,blue(),0);
   String[][] instructions={{"进入「已下载的应用」或「已安装的服务」。","选择「实习打卡助手」，阅读系统提示后开启服务。","返回这里，检查是否显示「已连接」。"},
    {"点下方按钮，在系统提示中选择「允许」。","如果打开了通知设置，请开启应用通知及「任务状态」「打卡成功」分类。如需顶部横幅，请允许悬浮通知。"},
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
   practice(card);
   line(body,"回到主页后，请展开「每日计划」设置自己的时间并保存。核对主页顶部的开关、星期、时段和「下次检查」。要暂停时，关闭开关后也要保存。",15,ink(),16);
   if(!prefs.contains("enabled"))line(body,"完成新手教程后会启用默认真实计划，若已在执行时段内，可能很快开始倒计时。",14,night?0xffffc983:0xff924400,12);
   else if(prefs.getBoolean("enabled",false))line(body,"原有自动计划仍按已保存的设置运行。",14,muted(),12);
   btn("已看完，返回主页",true,this::complete);
   btn("已看完，去设置真实计划",false,()->{setResult(RESULT_OK);complete();});
  }
  if(!planOnly&&page>0)btn("上一步",false,()->move(page-1));
  if(page<PLAN)btn(prefs.getBoolean(PLAN_SEEN,false)?"暂时跳过，进入主页":"跳过前面步骤，学习每日计划",false,this::complete);
  line(body,"可从主页「权限与教程」再次打开。",13,muted(),16);
  refresh();screen.post(()->screen.scrollTo(0,0));
 }
 EditText sampleField(LinearLayout card,String title,String example){
  line(card,title,14,muted(),12);
  EditText input=new EditText(this);
  input.setSingleLine();input.setText(example);input.setSelectAllOnFocus(true);
  add(card,input,4);return input;
 }
 void practice(LinearLayout card){
  line(card,"每日计划  ·  练习区",19,blue(),0);
  line(card,"① 打开下面的开关，试着安排工作日打卡。",15,ink(),12);
  Switch enabled=new Switch(this);
  enabled.setText("自动执行真实打卡（练习）");enabled.setMinimumHeight(dp(48));add(card,enabled,4);
  Switch limit=new Switch(this);
  limit.setText("每周成功 2 次后自动跳过（练习）");limit.setChecked(Wake.weeklyLimit(prefs));limit.setMinimumHeight(dp(48));add(card,limit,4);
  line(card,"开启后，如果周一和周三分别成功一次，本周其余日期就会跳过。下周按勾选的日期恢复，仍可手动打卡。",15,muted(),5);
  line(card,"② 点「周一至周五」，看看周六、周日是否取消勾选。也可以逐天选择。",15,ink(),12);
  line(card,"每周打卡日 · 可多选",15,muted(),12);
  CheckBox[] days=Ui.weekdayFields(card,Plan.ALL);
  line(card,"③ 试着把开始时间改成 08:30。截止时间是停止重试的时间，当晚不会再打一次卡。",15,ink(),20);
  EditText start=sampleField(card,"开始时间 · HH:mm","09:00");
  EditText end=sampleField(card,"截止时间 · HH:mm","21:00");
  line(card,"④ 下面两个 10 的单位不同。推迟后等 10 分钟再试，亮屏到点后倒计时 10 秒。锁屏时要先解锁确认。",15,ink(),14);
  EditText retry=sampleField(card,"重试与推迟间隔 · 分钟","10");
  EditText count=sampleField(card,"倒计时 · 秒","10");
  line(card,"⑤ 点「保存每日计划」预览结果。这里不会启动任务。",15,ink(),12);
  Button save=Ui.button(this,"保存每日计划（练习）",true);add(card,save,10);
  save.setOnClickListener(v->{
   int mask=0;
   for(int i=0;i<7;i++)if(days[i].isChecked())mask|=1<<i;
   String result;
   try{
    result=Practice.preview(enabled.isChecked(),mask,start.getText().toString(),end.getText().toString(),
      retry.getText().toString(),count.getText().toString());
    if(enabled.isChecked())result+=limit.isChecked()?"\n每周成功 2 次后跳过":"\n每周次数不限";
   }catch(IllegalArgumentException e){
    new AlertDialog.Builder(this).setTitle("再试一次").setMessage(e.getMessage()).setPositiveButton("返回练习",null).show();
    return;
   }
   new AlertDialog.Builder(this).setTitle("练习结果").setMessage(result+"\n\n真实计划没有改变。")
    .setPositiveButton("知道了",null).show();
  });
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