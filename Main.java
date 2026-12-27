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
 void refresh(){
 int w=0,m=0;LocalDate date=LocalDate.now();
 for(int i=0;i<31;i++){LocalDate d=date.minusDays(i);if(a.getString(d.toString(),"").startsWith("成功")){if(i<date.getDayOfWeek().getValue())w++;if(i<date.getDayOfMonth())m++;}}
 status.setText("今日   "+(state(this).isEmpty()?(plannedToday(this)?"未完成":"无自动计划"):state(this))+"\n本周 "+w+" 天    本月 "+m+" 天   ·   本机记录\n"+(Helper.live==null?"无障碍未连接":"无障碍已连接")+"  ·  "+(Ui.notifications(this)?"通知已开":"通知已关")+"\n"+(a.getBoolean("enabled",false)?"自动打卡已开":"自动打卡已关")+"   "+clock(a.getInt("start",510))+" – "+clock(a.getInt("end",1260))+"\n"+Plan.describe(a.getInt("days",Plan.ALL))+"\n"+summary(this));
 }
 String version;
 boolean checking, manualCheck, resumed;
 long lastCheck = -60000;
 Release pending;
 AlertDialog updateDialog;
 final UpdateInstaller installer=new UpdateInstaller(this);

 ScrollView home;
 View planHeader,planBody;
 void tutorial(boolean planOnly){
  startActivityForResult(new Intent(this,Guide.class).putExtra(Guide.PLAN_ONLY,planOnly),Guide.REQUEST);
 }
 protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request==Guide.REQUEST&&result==RESULT_OK){
   if(planBody.getVisibility()!=View.VISIBLE)planHeader.performClick();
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

 protected void onPause(){resumed=false;super.onPause();}
 protected void onDestroy(){
  installer.cancel();
  if(notice!=null){notice.setOnDismissListener(null);notice.dismiss();}
  if(updateDialog!=null)updateDialog.dismiss();
  super.onDestroy();
 }
 protected void onResume(){
  super.onResume();resumed=true;schedule(this);refresh();
  if(installer.active()){installer.resume();return;}
  if(!a.contains("enabled"))enabled.setChecked(false);
  else if(!initialized){enabled.setChecked(a.getBoolean("enabled",true));initialized=true;}
  resumeUpdates();
 }
 LinearLayout root;
 AlertDialog notice;
 boolean openingGuide,initialized;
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
  LinearLayout body=new LinearLayout(this);
  body.setOrientation(LinearLayout.VERTICAL);
  body.setPadding(dp(14),0,dp(14),dp(16));
  body.setVisibility(View.GONE);
  card.addView(body,-1,-2);
  head.setContentDescription(title+"，展开");
  head.setFocusable(true);
  head.setOnClickListener(v->{
   boolean open=body.getVisibility()!=View.VISIBLE;
   body.setVisibility(open?View.VISIBLE:View.GONE);
   action.setText(open?"收起":"展开");
   arrow.setRotation(open?180f:0f);
   head.setContentDescription(title+(open?"，收起":"，展开"));
  });
  box=body;
  return head;
 }

 CheckBox[] weekdayFields(){
  label("每周打卡日 · 可多选",15);
  CheckBox[] days=new CheckBox[7];
  int saved=a.getInt("days",Plan.ALL);
  LinearLayout row=null;
  int columns=getResources().getConfiguration().screenWidthDp<360||
    getResources().getConfiguration().fontScale>1.1f?2:3;
  for(int i=0;i<7;i++){
   if(i%columns==0){row=new LinearLayout(this);add(row);}
   CheckBox day=new CheckBox(this);
   day.setText("周"+"一二三四五六日".charAt(i));day.setTextSize(15);
   day.setChecked(Plan.selected(saved,i+1));day.setMinimumHeight(dp(48));
   row.addView(day,new LinearLayout.LayoutParams(0,-2,1));
   days[i]=day;
  }
  LinearLayout quick=new LinearLayout(this);add(quick);
  Ui.choice(quick,"全选").setOnClickListener(v->{for(CheckBox d:days)d.setChecked(true);});
  Ui.choice(quick,"周一至周五").setOnClickListener(v->{for(int i=0;i<7;i++)days[i].setChecked(i<5);});
  Ui.choice(quick,"清空").setOnClickListener(v->{for(CheckBox d:days)d.setChecked(false);});
  return days;
 }

 void announcement(){
  if(notice!=null&&notice.isShowing())return;
  notice=new AlertDialog.Builder(this).setTitle("更新公告  v"+version)
   .setMessage(R.string.announcement).setCancelable(false)
   .setPositiveButton("知道了",(d,i)->a.edit().putString("noticeSeen",version).apply()).create();
  notice.setOnDismissListener(d->{
   if(resumed&&!isFinishing()&&!isDestroyed()&&!isChangingConfigurations())resumeUpdates();
  });
  notice.show();
 }

 void resumeUpdates(){
  if(notice!=null&&notice.isShowing())return;
  if(GuideFlow.showNotice(version,a.getString("noticeSeen",""))){announcement();return;}
  if(openingGuide){
   openingGuide=false;
   tutorial(false);
   return;
  }
  if(pending!=null)showUpdate();
  else if((updateDialog==null||!updateDialog.isShowing())&&SystemClock.elapsedRealtime()-lastCheck>=60000)
   checkUpdate(false);
 }
 public void onCreate(Bundle b){
 super.onCreate(b);if(getActionBar()!=null)getActionBar().hide();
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
 status=label("",15);status.setTextColor(dark?0xffc6ddff:0xff17437d);
 status.setBackground(Ui.round(this,dark?0xff193354:0xffe1edff,16));
 status.setPadding(dp(16),dp(14),dp(16),dp(14));status.setLineSpacing(dp(4),1f);

 planHeader=section("每日计划");planBody=box;
 button("每日计划怎么设置？",()->tutorial(true));
 enabled=toggle("自动执行真实打卡","enabled");
 enabled.setChecked(a.getBoolean("enabled",true));
 label("亮屏时倒计时执行，锁屏时等解锁确认。星期仅限制自动打卡。",14);
 CheckBox[] days=weekdayFields();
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
      ||enabled.isChecked()!=a.getBoolean("enabled",false))
    edit.remove("later").remove("locked").remove("hold").remove("warn");
   edit.remove("probe").putInt("days",mask).putInt("start",x).putInt("end",y)
    .putInt("retry",r).putInt("count",n).putBoolean("enabled",enabled.isChecked()).apply();
   schedule(this);
   log(this,enabled.isChecked()?"已保存计划 "+format(a.getLong("next",0)):"已关闭自动任务");
   refresh();Toast.makeText(this,"每日计划已保存",Toast.LENGTH_SHORT).show();
  }catch(IllegalArgumentException|java.time.DateTimeException e){
   dialog("检查设置","请使用 08:30 格式，开始早于截止，间隔 1–180 分钟，倒计时 1–120 秒。");
  }
 });
 section("手动打卡与模拟");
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
 button("测试通知",()->tell(this,"通知测试成功"));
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

 openingGuide=GuideFlow.auto(a.getBoolean("introDone",false),b!=null&&!GuideFlow.showNotice(version,a.getString("noticeSeen","")));

 }
}
