package cn.local.intern;
import java.time.*;
import java.util.*;

class JournalTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  Set<String> pool=new HashSet<>(Arrays.asList(JournalText.PARAGRAPHS));
  check(pool.size()==50&&JournalText.PARAGRAPHS.length==50);
  for(String s:pool)check(s.replaceAll("[^一-龥]","").length()==50);
  Random r=new Random(18);
  Set<String> seen=new HashSet<>();
  for(int i=0;i<1000;i++){
   String[] pieces=JournalText.draw(r).split("\n\n");
   Set<String> unique=new HashSet<>(Arrays.asList(pieces));
   check(pieces.length==5&&unique.size()==5&&pool.containsAll(unique));
   seen.addAll(unique);
  }
  check(seen.equals(pool));
  String prev=JournalText.draw(r);
  for(int i=0;i<1000;i++){
   String next=JournalText.draw(r,prev);
   check(Collections.disjoint(Arrays.asList(prev.split("\n\n")),Arrays.asList(next.split("\n\n"))));
   prev=next;
  }
  check(!JournalPlan.verified(false,true,false,false));
  check(JournalPlan.verified(false,false,true,true));
  check(JournalPlan.verified(true,true,false,false));
  check(!JournalPlan.verified(true,true,true,false));
  check(!JournalPlan.verified(true,false,false,false));
  check(JournalPlan.scrollAction(0,true,true)==JournalPlan.SHOW);
  check(JournalPlan.scrollAction(1,true,true)==JournalPlan.FORWARD);
  check(JournalPlan.scrollAction(2,true,true)==JournalPlan.SWIPE);
  check(JournalPlan.scrollAction(0,false,false)==JournalPlan.SWIPE);
  check(JournalPlan.scrollAction(6,false,false)==JournalPlan.STOP);
  for(int i=0;i<365;i++){
   LocalDate today=LocalDate.of(2027,1,1).plusDays(i);
   LocalDate start=JournalPlan.monday(today);
   check(start.getDayOfWeek()==DayOfWeek.MONDAY&&!today.isBefore(start)&&today.isBefore(start.plusDays(7)));
  }
  LocalDate monday=LocalDate.of(2026,12,28);
  check(JournalPlan.range(monday).equals("2026-12-28至2027-01-03"));
  for(int i=0;i<7;i++){
   LocalDate d=monday.plusDays(i);
   check(JournalPlan.monday(d).equals(monday));
  }
  check(JournalPlan.follow(true,false,false,""));
  check(!JournalPlan.follow(false,false,false,""));
  check(!JournalPlan.follow(true,true,false,""));
  check(!JournalPlan.follow(true,false,true,""));
  for(String state:new String[]{"待核实","需检查","已提交"})
   check(!JournalPlan.follow(true,false,false,state));
  check(JournalPlan.success("本周周志已经提交，请勿重复提交"));
  check(JournalPlan.duplicate("周志|本周周志已经提交，|请勿重复提交|基本信息"));
  check(!JournalPlan.success("提交失败，请勿重复提交"));
  check(!JournalPlan.success("本周周志未提交"));
  check(JournalPlan.monday(monday.plusDays(7)).equals(monday.plusWeeks(1)));
  check(JournalPlan.success("周志提交成功！")&&JournalPlan.success("提交成功"));
  check(!JournalPlan.success("未提交成功")&&!JournalPlan.success("提交周志"));
 }
}
