package cn.local.intern;
public class GuideTest{
 static int checks;
 static void check(boolean x){if(!x)throw new AssertionError(checks);checks++;}
 public static void main(String[]args){
  check(GuideFlow.firstInstall(false,100,100,false));
  check(!GuideFlow.firstInstall(false,100,200,false));
  check(!GuideFlow.firstInstall(false,100,100,true));
  check(!GuideFlow.firstInstall(true,100,100,false));
  check(GuideFlow.showNotice("0.7",""));
  check(GuideFlow.showNotice("0.7","0.6"));
  check(!GuideFlow.showNotice("0.7","0.7"));
  check(GuideFlow.auto(false,false));check(!GuideFlow.auto(true,false));check(!GuideFlow.auto(false,true));check(!GuideFlow.auto(true,true));
  check(GuideFlow.step(-1)==0);check(GuideFlow.step(5)==4);check(GuideFlow.step(2)==2);
  for(int i=0;i<4;i++){
   boolean[] flags=new boolean[4];
   String before=GuideFlow.state(i,false,false,false,false);
   flags[i]=true;check(!before.equals(GuideFlow.state(i,flags[0],flags[1],flags[2],flags[3])));
   flags[i]=false;check(before.equals(GuideFlow.state(i,!flags[0]&&i!=0,i!=1,i!=2,i!=3)));
  }
  System.out.println("Guide checks PASS: "+checks);
 }
}