package cn.local.intern;
final class GuideFlow {
 static boolean firstInstall(boolean hasNotice,long installed,long updated,boolean hasIntro){
  return !hasNotice&&installed==updated&&!hasIntro;
 }
 static boolean showNotice(String current,String seen){return !current.equals(seen);}
 static int step(int i){return Math.max(0,Math.min(i,4));}
 static boolean auto(boolean done,boolean restored){return !done&&!restored;}
 static String[] names={"无障碍服务","任务通知","精确闹钟","小米后台设置","首次模拟"};
 static String state(int i,boolean service,boolean notify,boolean precise,boolean manual){
  switch(i){
   case 0:return service?"已连接":"未连接";
   case 1:return notify?"已开启":"未开启";
   case 2:return precise?"可用":"未开启";
   case 3:return manual?"已手动核对":"需手动核对";
   default:return service?"可开始模拟":"请先连接无障碍服务";
  }
 }
}