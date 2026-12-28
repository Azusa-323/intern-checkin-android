package cn.local.intern;
class CheckinEntryTest {
 static int checks;
 static void check(boolean ok){if(!ok)throw new AssertionError(checks);checks++;}
 static boolean tap(CheckinEntry e,long t,int stage){return e.shouldTap(t,stage,true,true,true,false);}
 public static void main(String[] args){
  CheckinEntry e=new CheckinEntry();
  check(!tap(e,0,2));check(!tap(e,699,2));check(tap(e,700,2));
  check(!tap(e,1500,3));check(!tap(e,3699,3));check(tap(e,3700,3));
  check(!tap(e,4700,3));check(tap(e,6700,3));check(e.attempts()==3);
  for(int n=7000;n<30000;n+=350)check(!tap(e,n,3));
  for(int missing=0;missing<3;missing++){
   e=new CheckinEntry();
   for(int n=0;n<30;n++)check(!e.shouldTap(n*350,2,missing!=0,missing!=1,missing!=2,false));
   check(!tap(e,12000,2));check(tap(e,12700,2));
   check(!e.shouldTap(14000,3,true,true,true,true));
   check(!tap(e,15000,3));check(!tap(e,19000,3));
  }
  e=new CheckinEntry();
  check(!tap(e,0,2));check(tap(e,700,2));
  check(!tap(e,2000,3));check(!e.shouldTap(3600,3,false,false,false,false));
  check(!tap(e,3800,3));check(tap(e,4500,3));
  for(int stage=4;stage<=7;stage++){
   e=new CheckinEntry();check(!tap(e,0,stage));check(!tap(e,3000,stage));
  }
  for(int stage=-2;stage<=7;stage++)for(int mask=0;mask<8;mask++)
   check(CheckinEntry.confirmed((mask&1)>0,(mask&2)>0,stage,(mask&4)>0)==(stage==7&&mask==5));
  System.out.println("Entry and success checks PASS: "+checks);
 }
}
