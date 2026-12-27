package cn.local.intern;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;

final class Practice {
 static String preview(boolean enabled,int mask,String start,String end,String retry,String count){
  if(enabled&&mask==0)throw new IllegalArgumentException("开启自动打卡时，请至少选择一天。");
  LocalTime from,to;
  try{
   from=LocalTime.parse(start.trim().replace('：',':'));
   to=LocalTime.parse(end.trim().replace('：',':'));
  }catch(DateTimeParseException e){
   throw new IllegalArgumentException("请按 24 小时制输入时间，例如 08:30。");
  }
  if(!from.isBefore(to))throw new IllegalArgumentException("开始时间要早于截止时间。");
  int minutes=number(retry,180,"重试间隔","分钟");
  int seconds=number(count,120,"倒计时","秒");
  if(!enabled)return "自动打卡已关。要练习开启，请打开开关后再保存。";
  return "自动打卡已开\n"+Plan.describe(mask)+"  "+from+" – "+to+
   "\n重试间隔 "+minutes+" 分钟  ·  倒计时 "+seconds+" 秒";
 }
 static int number(String value,int max,String label,String unit){
  try{
   int n=Integer.parseInt(value);
   if(n>0&&n<=max)return n;
  }catch(NumberFormatException ignored){}
  throw new IllegalArgumentException(label+"请填写 1 至 "+max+" 之间的整数，单位为"+unit+"。");
 }
}
