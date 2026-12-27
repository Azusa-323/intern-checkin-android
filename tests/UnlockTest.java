package cn.local.intern;
import static cn.local.intern.Plan.*;
class UnlockTest{
 static int count;
 static void check(long n,boolean lock,boolean pending,boolean unlock,boolean busy,int want){
 if(action(n,1000,50000,lock,pending,unlock,busy)!=want)throw new AssertionError(count);
 count++;
 }
 public static void main(String[]args){
 check(900,false,false,true,false,NONE);
 check(1000,false,false,false,false,RUN);
 check(1000,true,false,false,false,WAIT);
 check(2000,true,true,true,false,WAIT);
 check(2000,false,true,true,false,ASK);
 check(2000,false,false,true,false,ASK);
 check(2000,false,true,false,false,ASK);
 check(2000,false,true,true,true,NONE);
 check(49000,false,false,false,false,ASK);
 check(50000,false,true,true,false,NONE);
 if(action(2000,0,3000,false,false,true,false)!=NONE)throw new AssertionError();
 System.out.println("Unlock checks PASS: "+(count+1));
 }
}