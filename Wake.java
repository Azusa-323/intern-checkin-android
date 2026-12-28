package cn.local.intern;
import android.app.*;
import android.content.*;
import android.os.*;
import java.time.*;
import java.util.*;
import java.net.*;
import org.json.JSONObject;
import java.io.*;
public class Wake extends BroadcastReceiver {
 static SharedPreferences p(Context c){return c.getSharedPreferences("local",0);}
 static String day(){return LocalDate.now().toString();}
 static String state(Context c){return p(c).getString(day(),"");}
 static void mark(Context c,String s){p(c).edit().putString(day(),s).commit();}
 static long now(){return System.currentTimeMillis();}
 static long time(Context c,String k,int d){return LocalDate.now().atStartOfDay().plusMinutes(p(c).getInt(k,d)).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();}
 static boolean weeklyLimit(SharedPreferences a){return a.getBoolean("weeklyLimit",true);}
 static int weeklyCount(SharedPreferences a,LocalDate today){
  return Plan.successesThisWeek(today,key->a.getString(key,""));
 }
 static boolean capped(SharedPreferences a,LocalDate today){
  return weeklyLimit(a)&&Plan.reached(true,weeklyCount(a,today));
 }
 static boolean plannedToday(Context c){
  SharedPreferences a=p(c);
  LocalDate today=LocalDate.now();
  return a.getBoolean("enabled",false)&&Plan.selected(a.getInt("days",Plan.ALL),today.getDayOfWeek().getValue())&&!capped(a,today);
 }
 static boolean due(Context c){
 SharedPreferences a=p(c);
 return plannedToday(c)&&state(c).isEmpty()&&now()>=time(c,"start",510)&&now()<time(c,"end",1260)&&now()>=a.getLong("later",0);
 }
 static void log(Context c,String s){
 SharedPreferences a=p(c); StringBuilder b=new StringBuilder(LocalDateTime.now().withNano(0).toString().replace('T',' ')+"  "+s+"\n");
 String limit=LocalDate.now().minusDays(89).toString();
 for(String line:a.getString("history","").split("\n"))if(line.compareTo(limit)>=0)b.append(line).append('\n');
 a.edit().putString("history",b.toString()).apply();
 }
 static final int TASK=1,SUCCESS=2,TEST=3;
 static final String TASK_CHANNEL="task",SUCCESS_CHANNEL="checkin_success";
 static void channels(Context c){
  NotificationManager n=c.getSystemService(NotificationManager.class);
  n.createNotificationChannel(new NotificationChannel(TASK_CHANNEL,"任务状态",NotificationManager.IMPORTANCE_HIGH));
  NotificationChannel success=new NotificationChannel(SUCCESS_CHANNEL,"打卡成功",NotificationManager.IMPORTANCE_HIGH);
  success.setDescription("打卡完成时显示通知，也用于测试横幅");
  n.createNotificationChannel(success);
 }
 static void tell(Context c,String s){tell(c,s,TASK);}
 static void tell(Context c,String s,int kind){
 log(c,s);
 NotificationManager n=c.getSystemService(NotificationManager.class);
 try{
  channels(c);
  boolean completion=kind==SUCCESS||kind==TEST;
  String channel=completion?SUCCESS_CHANNEL:TASK_CHANNEL;
  String title=kind==SUCCESS?"打卡成功":kind==TEST?"通知测试":"实习打卡助手";
  String text=kind==SUCCESS?"企业微信已确认本次打卡 · "+day():kind==TEST?"这是打卡成功通知的预览，未执行打卡。":s;
  PendingIntent open=PendingIntent.getActivity(c,1,new Intent(c,Main.class),PendingIntent.FLAG_IMMUTABLE);
  Notification notification=new Notification.Builder(c,channel)
    .setSmallIcon(completion?R.drawable.ic_checkin:R.drawable.icon)
    .setContentTitle(title).setContentText(text).setStyle(new Notification.BigTextStyle().bigText(text))
    .setShowWhen(true).setWhen(now()).setContentIntent(open).setAutoCancel(true).build();
  if(n.areNotificationsEnabled()&&n.getNotificationChannel(channel).getImportance()!=NotificationManager.IMPORTANCE_NONE)
   n.notify(kind,notification);
  else log(c,"系统通知未开启 · "+title);
 }catch(RuntimeException e){log(c,"通知发送失败 · "+e.getClass().getSimpleName());}
 SharedPreferences a=p(c); String token=a.getString("token","").trim();
 if(token.isEmpty()||s.startsWith("模拟"))return;
 String msg=LocalDateTime.now().withNano(0)+" "+s;
 new Thread(()->{
 try{
 HttpURLConnection h=(HttpURLConnection)new URL("https://www.pushplus.plus/send").openConnection();
 h.setInstanceFollowRedirects(false);h.setConnectTimeout(7000);h.setReadTimeout(7000);h.setDoOutput(true);h.setRequestProperty("Content-Type","application/json");
 try(OutputStream o=h.getOutputStream()){o.write(new JSONObject().put("token",token).put("title","实习打卡助手").put("content",msg).toString().getBytes("UTF-8"));}
 try(BufferedReader r=new BufferedReader(new InputStreamReader(h.getInputStream()))){if(new JSONObject(r.readLine()).optInt("code")!=200)throw new IOException();}
 }catch(Exception e){new Handler(Looper.getMainLooper()).post(()->log(c,"PushPlus 发送失败，请检查网络或令牌"));}
 }).start();
 }
 static boolean precise(Context c){return Build.VERSION.SDK_INT<31||c.getSystemService(AlarmManager.class).canScheduleExactAlarms();}
 static String format(long t){return Instant.ofEpochMilli(t).atZone(ZoneId.systemDefault()).format(java.time.format.DateTimeFormatter.ofPattern("MM-dd HH:mm:ss"));}
 static String summary(Context c){
 SharedPreferences a=p(c);long t=a.getLong("next",0);
 long requested=target(c);
 return (requested>0&&a.getLong("hold",0)==requested?"\n待解锁确认":"")+(t>0?"\n下次检查  "+format(t):"");
 }
 static void schedule(Context c){
 AlarmManager am=c.getSystemService(AlarmManager.class);
 PendingIntent pi=PendingIntent.getBroadcast(c,0,new Intent(c,Wake.class),PendingIntent.FLAG_IMMUTABLE);
 SharedPreferences a=p(c);long probe=a.getLong("probe",0);
 long t=0;
 if(a.getBoolean("enabled",false)){
 long start=time(c,"start",510),end=time(c,"end",1260);
 LocalDate today=LocalDate.now();
 int offset=Plan.nextOffset(a.getInt("days",Plan.ALL),today.getDayOfWeek().getValue(),capped(a,today));
 if(offset>0){
  long nextDay=today.plusDays(offset).atStartOfDay().plusMinutes(a.getInt("start",510))
    .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
  t=Plan.next(now(),start,end,nextDay,a.getLong("later",0),!plannedToday(c)||!state(c).isEmpty());
 }
 }else if(probe>0)t=probe;
 long requested=target(c);
 if(requested>0&&requested<=now()&&(a.getLong("hold",0)==requested||Helper.live!=null&&Helper.live.busy)){
 long limit=a.getBoolean("enabled",false)?time(c,"end",1260):requested+3600000L;
 if(limit>now())t=Math.min(limit,now()+60000);
 }
 a.edit().putLong("next",t).apply();
 if(Helper.live!=null)Helper.live.arm(t);
 if(t==0){am.cancel(pi);return;}
 try{if(precise(c)){am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,t,pi);return;}}catch(SecurityException ignored){}
 am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,t,pi);
 }
 static void delay(Context c){p(c).edit().putLong("later",Math.min(time(c,"end",1260),now()+60000L*p(c).getInt("retry",10))).apply();schedule(c);}
 public void onReceive(Context c,Intent i){if(Journal.ACTION.equals(i.getAction()))return;fire(c,i.getAction()==null?"系统闹钟":"系统重新调度");}
 static long target(Context c){
 SharedPreferences a=p(c);
 if(!a.getBoolean("enabled",false))return a.getLong("probe",0);
 if(!plannedToday(c)||!state(c).isEmpty())return 0;
 return Math.max(time(c,"start",510),a.getLong("later",0));
 }
 static boolean screenLocked(Context c){
 KeyguardManager k=c.getSystemService(KeyguardManager.class);
 return !c.getSystemService(PowerManager.class).isInteractive()||k.isKeyguardLocked()||k.isDeviceLocked();
 }
 static void hold(Context c,long t){
 SharedPreferences a=p(c);
 if(a.getLong("hold",0)!=t){a.edit().putLong("hold",t).apply();log(c,"已到点，等待解锁确认");}
 }
 static void fire(Context c,String source){
 SharedPreferences a=p(c);
 long n=now(),t=target(c);
 boolean probe=!a.getBoolean("enabled",false);
 long end=probe?t+3600000L:time(c,"end",1260);
 if(t>0&&n>=end){
 if(probe){a.edit().remove("probe").remove("hold").apply();log(c,"模拟任务已过期");}
 else {mark(c,"已截止");tell(c,"今日已截止，请核对记录");}
 schedule(c);return;
 }
 Helper service=Helper.live;
 int action=Plan.action(n,t,end,screenLocked(c),a.getLong("hold",0)==t||a.getBoolean("locked",false),
 source.equals("解锁检查"),service!=null&&service.busy);
 if(action==Plan.WAIT||service==null&&action!=Plan.NONE){
 hold(c,t);
 if(service==null&&!day().equals(a.getString("warn",""))){
 a.edit().putString("warn",day()).apply();tell(c,"无障碍未连接，恢复服务后等待确认");
 }
 }else if(action==Plan.ASK||action==Plan.RUN){
 log(c,source+"已触发");
 a.edit().remove("locked").apply();
 if(action==Plan.ASK){hold(c,t);service.ask(probe,t,end);}
 else {
 if(probe)a.edit().remove("probe").apply();
 service.begin(probe,false);
 if(!probe&&due(c))delay(c);
 }
 }
 schedule(c);
 }
}