package cn.local.intern;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

final class Ui {
 static int dp(Context c,int n){return Math.round(c.getResources().getDisplayMetrics().density*n);}
 static boolean dark(Context c){return (c.getResources().getConfiguration().uiMode&48)==32;}
 static GradientDrawable round(Context c,int color,int radius){
  GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(c,radius));return g;
 }
 static Button button(Context c,String text,boolean primary){
  Button b=new Button(c);boolean night=dark(c);
  b.setStateListAnimator(null);b.setElevation(0);b.setTranslationZ(0);b.setOutlineProvider(null);
  b.setBackgroundTintList(null);b.setAllCaps(false);b.setText(text);b.setTextSize(16);
  b.setMinWidth(0);b.setMinimumWidth(0);b.setGravity(Gravity.CENTER);
  b.setMinHeight(dp(c,50));b.setMinimumHeight(dp(c,50));b.setPadding(dp(c,12),dp(c,10),dp(c,12),dp(c,10));
  b.setTextColor(primary?0xffffffff:night?0xffc1d9ff:0xff154b9d);
  int fill=primary?0xff185bc7:night?0xff223753:0xffe7efff;
  b.setBackground(new RippleDrawable(ColorStateList.valueOf(primary?0x44ffffff:0x33266adb),round(c,fill,14),round(c,0xffffffff,14)));
  return b;
 }
 static Button choice(LinearLayout row,String s){
  Context c=row.getContext();Button b=button(c,s,row.getChildCount()==0);
  b.setTextSize(14);b.setPadding(dp(c,3),dp(c,8),dp(c,3),dp(c,8));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
  lp.topMargin=dp(c,12);if(row.getChildCount()>0)lp.setMarginStart(dp(c,6));row.addView(b,lp);return b;
 }
 static CheckBox[] weekdayFields(LinearLayout host,int saved){
  Context c=host.getContext();

  CheckBox[] days=new CheckBox[7];

  LinearLayout row=null;
  int columns=c.getResources().getConfiguration().screenWidthDp<360||
    c.getResources().getConfiguration().fontScale>1.1f?2:3;
  for(int i=0;i<7;i++){
   if(i%columns==0){row=new LinearLayout(c);host.addView(row,-1,-2);}
   CheckBox day=new CheckBox(c);
   day.setText("周"+"一二三四五六日".charAt(i));day.setTextSize(15);
   day.setChecked(Plan.selected(saved,i+1));day.setMinimumHeight(dp(c,48));
   row.addView(day,new LinearLayout.LayoutParams(0,-2,1));
   days[i]=day;
  }
  LinearLayout quick=new LinearLayout(c);host.addView(quick,-1,-2);
  Ui.choice(quick,"全选").setOnClickListener(v->{for(CheckBox d:days)d.setChecked(true);});
  Ui.choice(quick,"周一至周五").setOnClickListener(v->{for(int i=0;i<7;i++)days[i].setChecked(i<5);});
  Ui.choice(quick,"清空").setOnClickListener(v->{for(CheckBox d:days)d.setChecked(false);});
  return days;
 }

 static boolean notifications(Context c){
  android.app.NotificationManager m=c.getSystemService(android.app.NotificationManager.class);
  return m.areNotificationsEnabled()&&!blocked(m,Wake.TASK_CHANNEL)&&!blocked(m,Wake.SUCCESS_CHANNEL);
 }
 static boolean blocked(android.app.NotificationManager m,String id){
  android.app.NotificationChannel channel=m.getNotificationChannel(id);
  return channel!=null&&channel.getImportance()==android.app.NotificationManager.IMPORTANCE_NONE;
 }
 static void notificationSettings(android.app.Activity c){
  if(android.os.Build.VERSION.SDK_INT>=33&&c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0&&!Wake.p(c).getBoolean("askedNotify",false)){
   Wake.p(c).edit().putBoolean("askedNotify",true).apply();
   c.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);return;
  }
  android.app.NotificationManager manager=c.getSystemService(android.app.NotificationManager.class);
  String channel=blocked(manager,Wake.TASK_CHANNEL)?Wake.TASK_CHANNEL:
    blocked(manager,Wake.SUCCESS_CHANNEL)?Wake.SUCCESS_CHANNEL:null;
  Intent i=new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,c.getPackageName());
  if(manager.areNotificationsEnabled()&&channel!=null)i.setAction(android.provider.Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_CHANNEL_ID,channel);
  try{c.startActivity(i);}catch(Exception e){Toast.makeText(c,"请在系统设置中搜索应用通知",1).show();}
 }
}