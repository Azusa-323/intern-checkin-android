package cn.local.intern;

class WeekTest {
 public static void main(String[] args){
  for(int mask=0;mask<=127;mask++)for(int day=1;day<=7;day++){
   java.time.DayOfWeek today=java.time.DayOfWeek.of(day);
   java.util.Set<java.time.DayOfWeek> selected=java.util.EnumSet.noneOf(java.time.DayOfWeek.class);
   for(java.time.DayOfWeek d:java.time.DayOfWeek.values())if((mask>>d.ordinal()&1)==1)selected.add(d);
   if(Plan.selected(mask,day)!=selected.contains(today))throw new AssertionError();
   int offset=Plan.daysUntilNext(mask,day);
   if(mask==0){if(offset!=0)throw new AssertionError();continue;}
   if(offset<1||offset>7||!selected.contains(today.plus(offset)))throw new AssertionError();
   for(int i=1;i<offset;i++)if(selected.contains(today.plus(i)))throw new AssertionError();
  }
  System.out.println("Week schedules PASS: 896");
 }
}
