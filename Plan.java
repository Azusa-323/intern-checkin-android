package cn.local.intern;
import java.time.LocalDate;
import java.util.function.Function;

final class Plan {
 static int successesThisWeek(LocalDate today, Function<String,String> record){
  int count=0;
  for(int i=0;i<today.getDayOfWeek().getValue();i++)
   if(record.apply(today.minusDays(i).toString()).startsWith("成功"))count++;
  return count;
 }
 static boolean reached(boolean limit,int successes){return limit&&successes>=2;}
 static int nextOffset(int days,int weekday,boolean reached){
  if(!reached)return daysUntilNext(days,weekday);
  for(int next=1;next<=7;next++)if(selected(days,next))return 7-weekday+next;
  return 0;
 }
 static final int ALL=127;
 static boolean selected(int days,int weekday){
  return (days & (1 << (weekday-1)))!=0;
 }
 static int daysUntilNext(int days,int weekday){
  for(int offset=1;offset<=7;offset++)
   if(selected(days,(weekday-1+offset)%7+1))return offset;
  return 0;
 }
 static String describe(int days){
  if(days==ALL)return "每天";
  if(days==31)return "周一至周五";
  if(days==96)return "周六、周日";
  if(days==0)return "未选日期";
  StringBuilder text=new StringBuilder("周");
  for(int i=1;i<=7;i++)if(selected(days,i)){
   if(text.length()>1)text.append("、");
   text.append("一二三四五六日".charAt(i-1));
  }
  return text.toString();
 }
 static final int NONE=0,WAIT=1,ASK=2,RUN=3;
 static int action(long now,long target,long end,boolean locked,boolean pending,boolean unlock,boolean busy){
 if(target<=0||now<target||now>=end||busy)return NONE;
 if(locked)return WAIT;
 if(pending||unlock||now-target>10000)return ASK;
 return RUN;
 }
 static long next(long now,long start,long end,long nextDay,long retry,boolean finished){
 if(finished||now>=end)return nextDay;
 if(now<start)return Math.min(end,Math.max(start,retry));
 return Math.min(end,Math.max(now+500,retry));
 }
}