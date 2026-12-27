package cn.local.intern;
public class GuideTest{
 static int checks;
 static void check(boolean x){if(!x)throw new AssertionError(checks);checks++;}
 public static void main(String[]args){
  check(GuideFlow.showNotice("0.8",""));
  check(GuideFlow.showNotice("0.8","0.7"));
  check(!GuideFlow.showNotice("0.8","0.8"));
  check(GuideFlow.destination(false,false)==GuideFlow.INTRO);
  check(GuideFlow.destination(false,true)==GuideFlow.INTRO);
  check(GuideFlow.destination(true,false)==GuideFlow.PRACTICE);
  check(GuideFlow.destination(true,true)==GuideFlow.HOME);
  check(GuideFlow.step(-1)==0);check(GuideFlow.step(4)==4);check(GuideFlow.step(5)==5);check(GuideFlow.step(6)==5);check(GuideFlow.PAGES==6);check(GuideFlow.step(2)==2);
  for(int i=0;i<4;i++){
   boolean[] flags=new boolean[4];
   String before=GuideFlow.state(i,false,false,false,false);
   flags[i]=true;check(!before.equals(GuideFlow.state(i,flags[0],flags[1],flags[2],flags[3])));
   flags[i]=false;check(before.equals(GuideFlow.state(i,!flags[0]&&i!=0,i!=1,i!=2,i!=3)));
  }
  System.out.println("Guide checks PASS: "+checks);
 }
}