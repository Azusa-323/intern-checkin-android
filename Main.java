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
 status.setText("今日   "+(state(this).isEmpty()?"未完成":state(this))+"\n本周 "+w+" 天    本月 "+m+" 天   ·   本机记录\n"+(Helper.live==null?"无障碍未连接":"无障碍已连接")+"  ·  "+(Ui.notifications(this)?"通知已开":"通知已关")+"\n"+(a.getBoolean("enabled",false)?"自动任务已开":"自动任务已关")+"   "+clock(a.getInt("start",510))+" – "+clock(a.getInt("end",1260))+"\n"+summary(this)+"\n"+a.getString("history","暂无日志").split("\n")[0]);
 }
 String version;
 boolean checking, manualCheck, resumed;
 long lastCheck = -60000;
 Release pending;
 AlertDialog updateDialog;

 void checkUpdate(boolean manual){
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
    runOnUiThread(()->finishCheck(result,false));
   }catch(Exception e){
    runOnUiThread(()->finishCheck(null,true));
   }
  },"github-update").start();
 }

 void finishCheck(Release result,boolean failed){
  checking=false;
  if(isFinishing()||isDestroyed())return;
  boolean notify=manualCheck;
  manualCheck=false;
  pending=result;
  if(!resumed)return;
  if(pending!=null)showUpdate();
  else if(notify&&failed)new AlertDialog.Builder(this).setTitle("检查更新失败")
   .setMessage("暂时无法获取版本信息。请稍后重试，或到 GitHub 查看最新版本。")
   .setPositiveButton("查看发布页",(d,i)->openLink(Release.HOME+"/releases/latest"))
   .setNegativeButton("关闭",null).show();
  else if(notify)Toast.makeText(this,"当前已是最新版本 v"+version,Toast.LENGTH_SHORT).show();
 }

 void showUpdate(){
  Release release=pending;
  pending=null;
  boolean apk=release.link.endsWith(".apk");
  updateDialog=new AlertDialog.Builder(this).setTitle("发现新版本 "+release.tag)
   .setMessage("当前版本 v"+version+(release.notes.isEmpty()?"":"\n\n"+release.notes)
    +(apk?"\n\n将从 GitHub 下载 APK，下载后请打开安装包确认安装。":"\n\n请前往 GitHub 查看安装包。"))
   .setPositiveButton(apk?"下载更新":"查看发布页",(d,i)->openLink(release.link))
   .setNegativeButton("稍后再说",null).show();
 }

 protected void onPause(){resumed=false;super.onPause();}
 protected void onDestroy(){
  if(updateDialog!=null)updateDialog.dismiss();
  super.onDestroy();
 }
 protected void onResume(){
  super.onResume();resumed=true;schedule(this);refresh();
  if(pending!=null)showUpdate();
  else if((updateDialog==null||!updateDialog.isShowing())&&SystemClock.elapsedRealtime()-lastCheck>=60000)
   checkUpdate(false);
 }
 public void onCreate(Bundle b){
 super.onCreate(b);if(getActionBar()!=null)getActionBar().hide();
 a=p(this);dark=(getResources().getConfiguration().uiMode&48)==32;
 SharedPreferences.Editor clean=a.edit();for(String k:a.getAll().keySet())if(k.matches("[0-9]{4}-..-..")&&k.compareTo(LocalDate.now().minusDays(89).toString())<0)clean.remove(k);clean.apply();
 ScrollView sc=new ScrollView(this);box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(18),dp(24),dp(18),dp(56));sc.addView(box);setContentView(sc);
 sc.setOnApplyWindowInsetsListener((v,in)->{android.graphics.Insets z=in.getInsets(WindowInsets.Type.systemBars());v.setPadding(z.left,z.top,z.right,z.bottom);return in;});
 try{version=getPackageManager().getPackageInfo(getPackageName(),0).versionName;}
 catch(android.content.pm.PackageManager.NameNotFoundException e){throw new IllegalStateException(e);}
 label("实习打卡助手  "+version,26);status=label("",16);status.setTextColor(dark?0xff99caff:0xff1454b8);
 button("使用教程与权限检查",()->startActivity(new Intent(this,Guide.class)));
 button("GitHub 项目主页",()->openLink(Release.HOME));
 button("检查更新",()->checkUpdate(true));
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
 label("每日计划",22);label("亮屏时按倒计时执行。锁屏到点后，解锁时弹窗，确认才运行。",14);Switch enabled=toggle("自动执行真实打卡","enabled");
 EditText start=field("开始时间 · HH:mm",clock(a.getInt("start",510))),end=field("截止时间",clock(a.getInt("end",1260))),retry=field("重试与推迟间隔 · 分钟",a.getInt("retry",10)+""),count=field("倒计时 · 秒",a.getInt("count",10)+"");
 Switch ocr=toggle("本地文字识别 · 实验性","ocr");
 label("仅在任务中截取屏幕匹配指定文字，不保存截图。请避免在任务中切换应用。",14);
 EditText token=field("PushPlus Token · 留空关闭微信推送",a.getString("token",""));token.setInputType(129);token.setSaveEnabled(false);
 button("保存设置",()->{try{
 int x=minutes(start),y=minutes(end),r=number(retry,180),n=number(count,120);if(x>=y)throw new IllegalArgumentException();
 if(x!=a.getInt("start",510)||y!=a.getInt("end",1260)||enabled.isChecked()!=a.getBoolean("enabled",false))a.edit().remove("later").remove("locked").remove("hold").remove("warn").apply();
 a.edit().remove("probe").putInt("start",x).putInt("end",y).putInt("retry",r).putInt("count",n).putBoolean("enabled",enabled.isChecked()).putBoolean("ocr",ocr.isChecked()).putString("token",token.getText().toString().trim()).apply();
 schedule(this);log(this,enabled.isChecked()?"已保存计划 "+format(a.getLong("next",0)):"已关闭自动任务");refresh();Toast.makeText(this,"设置已保存",0).show();
 }catch(Exception e){dialog("检查设置","请使用 08:30 格式，开始早于截止，间隔 1–180 分钟，倒计时 1–120 秒。");}});
 button("测试通知",()->tell(this,"通知测试成功"));
 button("打卡日历 · 近 90 天",()->{StringBuilder s=new StringBuilder();for(int i=0;i<90;i++){LocalDate d=LocalDate.now().minusDays(i);s.append(d+"  "+a.getString(d.toString(),"—")+"\n");}dialog("每日记录",s.toString());});
 button("运行日志",()->dialog("近 90 天",a.getString("history","暂无日志")));
 label("权限与后台运行",22);label("请先运行模拟测试。无障碍将读取并操作企业微信实习页面。小米系统请在应用信息中开启自启动、后台弹出界面，并将省电策略设为无限制。",15);
 button("无障碍设置",()->settings(Settings.ACTION_ACCESSIBILITY_SETTINGS));
 button("通知权限",()->Ui.notificationSettings(this));
 if(Build.VERSION.SDK_INT>=31)button("精确闹钟权限",()->settings(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM));
 button("应用信息与电池设置",()->settings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS));
 if(GuideFlow.auto(a.getBoolean("introDone",false),b!=null))startActivity(new Intent(this,Guide.class));
 }
}
