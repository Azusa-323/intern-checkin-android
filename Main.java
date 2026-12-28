package cn.local.intern;
import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.provider.Settings;
import android.widget.*;
import android.view.*;
import android.graphics.drawable.GradientDrawable;
import java.time.*;
import java.util.*;
import static cn.local.intern.Wake.*;
public class Main extends Activity {
 void openLink(String url){
  try{
   startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE));
  }catch(ActivityNotFoundException | SecurityException e){
   new AlertDialog.Builder(this).setTitle("无法打开 GitHub").setMessage(url)
    .setPositiveButton("复制链接",(dialog,which)->{
     getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("GitHub",url));
     if(Build.VERSION.SDK_INT<33)Toast.makeText(this,"已复制链接",Toast.LENGTH_SHORT).show();
    }).setNegativeButton("关闭",null).show();
  }
 }
 LinearLayout box;SharedPreferences a;TextView status;boolean dark;
 int dp(int x){return (int)(getResources().getDisplayMetrics().density*x);}
 void add(View v){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(7);box.addView(v,lp);}
 TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setPadding(8,12,8,8);add(t);return t;}
 void button(String s,Runnable r){
  Button b=Ui.button(this,s,s.startsWith("保存")||s.startsWith("模拟"));b.setOnClickListener(v->r.run());add(b);
 } EditText field(String title,String val){label(title,14);EditText e=new EditText(this);e.setSingleLine();e.setText(val);add(e);return e;}
 Switch toggle(String s,String key){Switch b=new Switch(this);b.setText(s);b.setChecked(a.getBoolean(key,false));b.setMinimumHeight(dp(48));add(b);return b;}
 String clock(int n){return String.format(Locale.US,"%02d:%02d",n/60,n%60);}
 int minutes(EditText e){LocalTime t=LocalTime.parse(e.getText().toString().trim().replace('：',':'));return t.getHour()*60+t.getMinute();}
 int number(EditText e,int max){int n=Integer.parseInt(e.getText().toString());if(n<1||n>max)throw new IllegalArgumentException();return n;}
 void dialog(String title,String s){new AlertDialog.Builder(this).setTitle(title).setMessage(s).setPositiveButton("关闭",null).show();}
 void confirm(String s,Runnable r){new AlertDialog.Builder(this).setMessage(s).setPositiveButton("确认",(d,i)->r.run()).setNegativeButton("取消",null).show();}
 void settings(String s){try{Intent i=new Intent(s);if(!s.equals(Settings.ACTION_ACCESSIBILITY_SETTINGS))i.setData(Uri.parse("package:"+getPackageName()));startActivity(i);}catch(Exception e){dialog("请手动打开系统设置","搜索相应权限");}}
 void runTask(boolean sim){if(Helper.live==null)dialog("无障碍未连接","请先在下方开启无障碍服务。");else Helper.live.begin(sim,true);}
 TextView autoStatus,permissions,planInfo;
 View signal;
 android.animation.ObjectAnimator pulse;
 final Handler statusHandler=new Handler(Looper.getMainLooper());
 final Runnable statusTick=new Runnable(){
  public void run(){
   if(!resumed)return;
   refresh();
   statusHandler.postDelayed(this,3000);
  }
 };
 TextView statusLine(LinearLayout parent){
  TextView line=new TextView(this);
  line.setTextSize(15);line.setTextColor(dark?0xffc6ddff:0xff17437d);
  line.setLineSpacing(dp(4),1f);
  parent.addView(line,-1,-2);
  return line;
 }
 void createStatus(){
  LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);
  card.setBackground(Ui.round(this,dark?0xff193354:0xffe1edff,16));
  card.setPadding(dp(16),dp(14),dp(16),dp(14));add(card);
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
  row.setBaselineAligned(false);card.addView(row,-1,-2);
  autoStatus=new TextView(this);autoStatus.setTextSize(16);
  autoStatus.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
  row.addView(autoStatus,-2,-2);
  signal=new View(this);signal.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  signal.setBackground(Ui.round(this,dark?0xff66e5ab:0xff12945b,8));
  LinearLayout.LayoutParams dot=new LinearLayout.LayoutParams(dp(8),dp(8));dot.setMarginStart(dp(7));
  row.addView(signal,dot);
  pulse=android.animation.ObjectAnimator.ofFloat(signal,View.ALPHA,1f,0.25f);
  pulse.setDuration(850);pulse.setRepeatMode(android.animation.ValueAnimator.REVERSE);
  pulse.setRepeatCount(android.animation.ValueAnimator.INFINITE);
  status=statusLine(card);status.setPadding(0,dp(7),0,0);
  planInfo=statusLine(card);planInfo.setPadding(0,dp(4),0,0);
  permissions=statusLine(card);permissions.setPadding(0,dp(6),0,0);
 }
 void updateSignal(boolean visible){
  signal.setVisibility(visible?View.VISIBLE:View.GONE);
  if(visible&&resumed&&android.animation.ValueAnimator.areAnimatorsEnabled()){
   if(!pulse.isStarted())pulse.start();
  }else{
   pulse.cancel();signal.setAlpha(1f);
  }
 }
 JournalPanel journalPanel;
 void refresh(){
  if(journalPanel!=null)journalPanel.refresh();
  LocalDate date=LocalDate.now();
  int w=weeklyCount(a,date),m=0;
  for(int i=0;i<date.getDayOfMonth();i++)
   if(a.getString(date.minusDays(i).toString(),"").startsWith("成功"))m++;
  boolean on=a.getBoolean("enabled",false),limited=weeklyLimit(a);
  boolean done=on&&Plan.reached(limited,w);
  boolean service=Helper.live!=null,notify=Ui.notifications(this),alarm=precise(this);
  boolean ready=service&&notify&&alarm;
  int red=dark?0xffffa7a7:0xffb4232a,green=dark?0xff6fe7af:0xff087348;
  autoStatus.setText(on?"自动打卡已开":"自动打卡已关");
  autoStatus.setTextColor(!ready?red:on?green:dark?0xffb4c6db:0xff536579);
  updateSignal(on&&ready);
  String today=state(this);
  if(today.isEmpty())today=done?"自动跳过":plannedToday(this)?"未完成":"无自动计划";
  status.setText("今日   "+today+"\n本周 "+w+" 天    本月 "+m+" 天   ·   本机记录");
  String limitText=done?"\n本周已达标，剩余日期自动跳过":on&&limited?"\n本周进度  "+w+" / 2":"";
  planInfo.setText(Plan.describe(a.getInt("days",Plan.ALL))+"   "+clock(a.getInt("start",510))+" – "+clock(a.getInt("end",1260))
   +limitText+summary(this));
  android.text.SpannableStringBuilder labels=new android.text.SpannableStringBuilder();
  String[] names={service?"无障碍已连接":"无障碍未连接",notify?"通知已开":"通知已关",alarm?"精确闹钟已授权":"精确闹钟未授权，可能延迟"};
  boolean[] ok={service,notify,alarm};
  for(int i=0;i<names.length;i++){
   if(i>0)labels.append(i==1?"  ·  ":"\n");
   int start=labels.length();labels.append(names[i]);
   if(!ok[i])labels.setSpan(new android.text.style.ForegroundColorSpan(red),start,labels.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  }
  permissions.setText(labels);
 }
 String version;
 boolean checking, manualCheck, resumed;
 long lastCheck = -60000;
 Release pending;
 AlertDialog updateDialog;
 final UpdateInstaller installer=new UpdateInstaller(this);

 ScrollView home;
 View planHeader;
 SectionBody planBody,manualBody;
 void tutorial(boolean planOnly){
  startActivityForResult(new Intent(this,Guide.class).putExtra(Guide.PLAN_ONLY,planOnly),Guide.REQUEST);
 }
 protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request==Guide.REQUEST&&!a.getBoolean(GuideFlow.PLAN_SEEN,false)){
   finish();
   return;
  }
  if(request==Guide.REQUEST&&result==RESULT_OK){
   planBody.setExpanded(true);
   home.post(()->home.smoothScrollTo(0,((View)planHeader.getParent()).getTop()-dp(8)));
  }
  if(request==UpdateInstaller.PERMISSION)installer.permissionResult();
 }

 void checkUpdate(boolean manual){
  if(installer.active())return;
  if(manual){
   manualCheck=true;
   Toast.makeText(this,"正在检查更新…",Toast.LENGTH_SHORT).show();
  }
  if(checking)return;
  checking=true;
  lastCheck=SystemClock.elapsedRealtime();
  new Thread(()->{
   try{
    Release result=UpdateCheck.latest(version);
    runOnUiThread(()->finishCheck(result,null));
   }catch(Exception e){
    runOnUiThread(()->finishCheck(null,UpdateNetwork.reason(e)));
   }
  },"github-update").start();
 }

 void finishCheck(Release result,String error){
  checking=false;
  if(isFinishing()||isDestroyed())return;
  boolean notify=manualCheck;
  manualCheck=false;
  pending=result;
  if(!resumed||notice!=null&&notice.isShowing())return;
  if(pending!=null)showUpdate();
  else if(notify&&error!=null)new AlertDialog.Builder(this).setTitle("检查更新失败")
   .setMessage("未能获取版本信息。\n\n"+error+"\n\n请稍后重试或切换网络。")
   .setPositiveButton("重试",(d,i)->checkUpdate(true))
   .setNegativeButton("关闭",null).show();
  else if(notify)Toast.makeText(this,"当前已是最新版本 v"+version,Toast.LENGTH_SHORT).show();
 }

 void showUpdate(){
  Release release=pending;
  pending=null;
  if(!release.downloadable()){
   dialog("更新暂不可用","暂未获取到完整的安装包信息，请稍后重新检查。");
   return;
  }
  updateDialog=new AlertDialog.Builder(this).setTitle("发现新版本 "+release.tag)
   .setMessage("当前版本 v"+version+(release.notes.isEmpty()?"":"\n\n"+release.notes)
    +"\n\n将在应用内下载并校验安装包，再由系统确认安装。")
   .setPositiveButton("下载并安装",(d,i)->installer.download(release))
   .setNegativeButton("稍后再说",null).show();
 }

 protected void onPause(){resumed=false;statusHandler.removeCallbacks(statusTick);updateSignal(false);super.onPause();}
 protected void onDestroy(){
  installer.cancel();
  if(notice!=null){notice.setOnDismissListener(null);notice.dismiss();}
  if(updateDialog!=null)updateDialog.dismiss();
  super.onDestroy();
 }
 protected void onResume(){
  super.onResume();resumed=true;schedule(this);statusHandler.removeCallbacks(statusTick);statusTick.run();
  if(installer.active()){installer.resume();return;}
  if(!a.contains("enabled"))enabled.setChecked(false);
  else if(!initialized){enabled.setChecked(a.getBoolean("enabled",true));initialized=true;}
  resumeUpdates();
 }
 LinearLayout root;
 AlertDialog notice;
 boolean initialized;
 Switch enabled;
 View section(String title){
  box=root;
  LinearLayout card=new LinearLayout(this);
  card.setOrientation(LinearLayout.VERTICAL);
  card.setBackground(Ui.round(this,dark?0xff192737:0xffffffff,16));
  add(card);
  LinearLayout head=new LinearLayout(this);
  head.setGravity(Gravity.CENTER_VERTICAL);
  head.setBaselineAligned(false);
  head.setPadding(dp(16),dp(14),dp(16),dp(14));
  head.setMinimumHeight(dp(58));
  card.addView(head,-1,-2);
  TextView name=new TextView(this);
  name.setIncludeFontPadding(false);
  name.setText(title);name.setTextSize(17);name.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
  name.setTextColor(dark?0xffedf3ff:0xff162f51);
  head.addView(name,new LinearLayout.LayoutParams(0,-2,1));
  TextView action=new TextView(this);
  action.setText("展开");action.setTextSize(14);
  action.setIncludeFontPadding(false);
  action.setGravity(Gravity.CENTER_VERTICAL);
  action.setTextColor(dark?0xff99caff:0xff1655b5);
  head.addView(action,new LinearLayout.LayoutParams(-2,-2));
  ImageView arrow=new ImageView(this);
  arrow.setImageResource(R.drawable.chevron_down);
  arrow.setColorFilter(action.getCurrentTextColor());
  arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  int iconSize=Math.round(action.getTextSize()*0.95f);
  LinearLayout.LayoutParams iconParams=new LinearLayout.LayoutParams(iconSize,iconSize);
  iconParams.setMarginStart(dp(4));
  head.addView(arrow,iconParams);
  SectionBody body=new SectionBody(this,title,head,action,arrow,()->manualBody);
  body.setPadding(dp(14),0,dp(14),dp(16));
  card.addView(body,-1,-2);
  box=body;
  return head;
 }

 void announcement(){
  if(notice!=null&&notice.isShowing())return;
  ScrollView history=new ScrollView(this);
  LinearLayout list=new LinearLayout(this);
  list.setOrientation(LinearLayout.VERTICAL);
  list.setPadding(dp(24),dp(6),dp(24),dp(12));
  history.addView(list);
  String[] entries=getResources().getStringArray(R.array.history);
  for(int i=0;i<entries.length;i+=2){
   TextView heading=new TextView(this);
   heading.setText(entries[i]);heading.setTextSize(17);
   heading.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
   heading.setTextColor(dark?android.graphics.Color.WHITE:android.graphics.Color.BLACK);
   heading.setPadding(0,dp(15),0,dp(6));list.addView(heading);
   TextView notes=new TextView(this);
   notes.setText(entries[i+1]);notes.setTextSize(15);
   notes.setLineSpacing(dp(3),1f);list.addView(notes);
  }
  notice=new AlertDialog.Builder(this).setTitle("更新公告")
   .setView(history).setCancelable(false)
   .setPositiveButton("知道了",(d,i)->a.edit().putString("noticeSeen",version).apply()).create();
  notice.setOnDismissListener(d->{
   if(resumed&&!isFinishing()&&!isDestroyed()&&!isChangingConfigurations())resumeUpdates();
  });
  notice.show();
 }

 void resumeUpdates(){
  if(isFinishing()||isDestroyed()||notice!=null&&notice.isShowing())return;
  if(GuideFlow.showNotice(version,a.getString("noticeSeen",""))){announcement();return;}
  int destination=GuideFlow.destination(a.getBoolean("introDone",false),a.getBoolean(GuideFlow.PLAN_SEEN,false));
  if(destination!=GuideFlow.HOME){
   tutorial(destination==GuideFlow.PRACTICE);
   return;
  }
  if(pending!=null)showUpdate();
  else if((updateDialog==null||!updateDialog.isShowing())&&SystemClock.elapsedRealtime()-lastCheck>=60000)
   checkUpdate(false);
 }
 public void onCreate(Bundle b){
 super.onCreate(b);Wake.channels(this);if(getActionBar()!=null)getActionBar().hide();
 a=p(this);dark=(getResources().getConfiguration().uiMode&48)==32;
 SharedPreferences.Editor clean=a.edit();for(String k:a.getAll().keySet())if(k.matches("[0-9]{4}-..-..")&&k.compareTo(LocalDate.now().minusDays(89).toString())<0)clean.remove(k);clean.apply();
 ScrollView sc=new ScrollView(this);home=sc;box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(18),dp(24),dp(18),dp(56));sc.addView(box);setContentView(sc);
 sc.setOnApplyWindowInsetsListener((v,in)->{android.graphics.Insets z=in.getInsets(WindowInsets.Type.systemBars());v.setPadding(z.left,z.top,z.right,z.bottom);return in;});
 try{
  android.content.pm.PackageInfo info=getPackageManager().getPackageInfo(getPackageName(),0);
  version=info.versionName;
  if(!a.contains("enabled")&&a.getBoolean("introDone",false))a.edit().putBoolean("enabled",true).apply();
 }
 catch(android.content.pm.PackageManager.NameNotFoundException e){throw new IllegalStateException(e);}
 root=box;
 sc.setBackgroundColor(dark?0xff101925:0xfff3f6fc);
 TextView title=label("实习打卡助手",26);
 title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
 createStatus();
 planHeader=section("每日计划");planBody=(SectionBody)box;
 enabled=toggle("自动执行真实打卡","enabled");
 enabled.setChecked(a.getBoolean("enabled",true));
 label("亮屏时倒计时执行，锁屏时等解锁确认。星期仅限制自动打卡。",14);
 Switch limit=toggle("每周成功 2 次后自动跳过","weeklyLimit");
 limit.setChecked(weeklyLimit(a));
 label("按本机周一至周日的成功记录计算，同一天只算一次。达标后本周不再自动打卡，仍可手动执行。",14);
 label("每周打卡日 · 可多选",15);
 CheckBox[] days=Ui.weekdayFields(box,a.getInt("days",Plan.ALL));
 EditText start=field("开始时间 · HH:mm",clock(a.getInt("start",510))),
  end=field("截止时间 · HH:mm",clock(a.getInt("end",1260))),
  retry=field("重试与推迟间隔 · 分钟",a.getInt("retry",10)+""),
  count=field("倒计时 · 秒",a.getInt("count",10)+"");
 button("保存每日计划",()->{
  try{
   int mask=0;
   for(int i=0;i<7;i++)if(days[i].isChecked())mask|=1<<i;
   if(enabled.isChecked()&&mask==0){dialog("请选择打卡日","开启自动打卡时至少选择一天。");return;}
   int x=minutes(start),y=minutes(end),r=number(retry,180),n=number(count,120);
   if(x>=y)throw new IllegalArgumentException();
   SharedPreferences.Editor edit=a.edit();
   if(x!=a.getInt("start",510)||y!=a.getInt("end",1260)||mask!=a.getInt("days",Plan.ALL)
      ||enabled.isChecked()!=a.getBoolean("enabled",false)||limit.isChecked()!=weeklyLimit(a))
    edit.remove("later").remove("locked").remove("hold").remove("warn");
   edit.remove("probe").putBoolean("weeklyLimit",limit.isChecked()).putInt("days",mask).putInt("start",x).putInt("end",y)
    .putInt("retry",r).putInt("count",n).putBoolean("enabled",enabled.isChecked()).apply();
   schedule(this);
   log(this,enabled.isChecked()?"已保存计划 "+format(a.getLong("next",0)):"已关闭自动任务");
   refresh();Toast.makeText(this,"每日计划已保存",Toast.LENGTH_SHORT).show();
  }catch(IllegalArgumentException|java.time.DateTimeException e){
   dialog("检查设置","请使用 08:30 格式，开始早于截止，间隔 1–180 分钟，倒计时 1–120 秒。");
  }
 });
 Journal.cancelLegacyAlarm(this);
 journalPanel=new JournalPanel(this);
 section("手动打卡与模拟");
 manualBody=(SectionBody)box;
 button("30 秒后模拟 · 不提交",()->{
 if(a.getBoolean("enabled",false)){dialog("请先暂停自动任务","关闭自动执行并保存后，再测试定时启动，以免实际提交。");return;}
 if(Helper.live==null||Helper.live.busy){dialog("暂时无法测试","请检查无障碍服务是否已连接或等待当前任务结束");return;}
 a.edit().remove("hold").putLong("probe",now()+30000).apply();log(this,"30 秒模拟已安排");schedule(this);refresh();
 });
 button("模拟测试 · 不提交",()->runTask(true));
 button("立即执行 · 真实提交",()->confirm("将按正式流程操作企业微信，确认今天尚未打卡？",()->runTask(false)));
 button("核对今日状态",()->new AlertDialog.Builder(this).setTitle("请先核对企业微信打卡明细").setItems(new String[]{"今天已成功","确认今天未打卡，允许执行","今天跳过"},(d,i)->{
 if(Helper.live!=null&&Helper.live.busy){dialog("操作中","请等待本次任务结束");return;}
 confirm("确认以人工核对结果更新今日状态？",()->{mark(this,new String[]{"成功 · 人工核实","","已跳过"}[i]);a.edit().putString("checked",i==1?day():"").remove("later").apply();log(this,"人工核实："+state(this));schedule(this);refresh();});}).show());
 section("打卡记录");
 button("打卡日历 · 近 90 天",()->{StringBuilder s=new StringBuilder();for(int i=0;i<90;i++){LocalDate d=LocalDate.now().minusDays(i);s.append(d+"  "+a.getString(d.toString(),"—")+"\n");}dialog("每日记录",s.toString());});
 button("运行日志",()->dialog("近 90 天",a.getString("history","暂无日志")));
 section("识别与消息推送");
 Switch ocr=toggle("本地文字识别 · 实验性","ocr");
 label("仅在任务中截取屏幕匹配指定文字，不保存截图。请避免在任务中切换应用。",14);
 EditText token=field("PushPlus Token · 留空关闭微信推送",a.getString("token",""));token.setInputType(129);token.setSaveEnabled(false);
 button("保存识别与推送设置",()->{
  a.edit().putBoolean("ocr",ocr.isChecked()).putString("token",token.getText().toString().trim()).apply();
  Toast.makeText(this,"识别与推送设置已保存",Toast.LENGTH_SHORT).show();
 });
 button("测试通知",()->tell(this,"通知测试成功",Wake.TEST));
 section("权限与教程");
 button("使用教程与权限检查",()->tutorial(false));
 button("每日计划使用教程",()->tutorial(true));
 label("请先运行模拟测试。无障碍将读取并操作企业微信实习页面。小米系统请在应用信息中开启自启动、后台弹出界面，并将省电策略设为无限制。",15);
 button("无障碍设置",()->settings(Settings.ACTION_ACCESSIBILITY_SETTINGS));
 button("通知权限",()->Ui.notificationSettings(this));
 if(Build.VERSION.SDK_INT>=31)button("精确闹钟权限",()->settings(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM));
 button("应用信息与电池设置",()->settings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS));
 section("关于与更新");
 label("实习打卡助手  v"+version,16);
 button("更新公告",this::announcement);
 button("GitHub 项目主页",()->openLink(Release.HOME));
 button("检查更新",()->checkUpdate(true));



 }
}
