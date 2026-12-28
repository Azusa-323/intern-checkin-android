package cn.local.intern;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
class WeeklyLimitTest {
 static int checks;
 static void check(boolean condition){if(!condition)throw new AssertionError(checks);checks++;}
 public static void main(String[] args){
  Map<String,String> data=new HashMap<>();
  java.util.function.Function<String,String> lookup=k->data.getOrDefault(k,"");
  LocalDate mon=LocalDate.of(2026,12,28);
  data.put("2026-12-27","成功 · 页面");
  data.put("2026-12-28","成功 08:30");
  data.put("2026-12-29","待核实");
  data.put("2026-12-30","已跳过");
  data.put("2026-12-31","已截止");
  data.put("2027-01-01","成功 · 人工核实");
  check(Plan.successesThisWeek(mon.plusDays(3),lookup)==1);
  check(Plan.successesThisWeek(mon.plusDays(4),lookup)==2);
  check(Plan.successesThisWeek(mon.plusDays(6),lookup)==2);
  check(Plan.successesThisWeek(mon.plusDays(7),lookup)==0);
  data.put("2027-01-01","成功 · 明细");
  check(Plan.successesThisWeek(mon.plusDays(6),lookup)==2);
  data.remove("2027-01-01");
  check(Plan.successesThisWeek(mon.plusDays(6),lookup)==1);
  for(int n=0;n<=7;n++){
   check(!Plan.reached(false,n));
   check(Plan.reached(true,n)==(n>=2));
  }
  for(int mask=0;mask<=127;mask++)for(int day=1;day<=7;day++){
   check(Plan.nextOffset(mask,day,false)==Plan.daysUntilNext(mask,day));
   int next=Plan.nextOffset(mask,day,true);
   check(next==(mask==0?0:8-day+Integer.numberOfTrailingZeros(mask)));
  }
  System.out.println("Weekly limit PASS: "+checks);
 }
}
