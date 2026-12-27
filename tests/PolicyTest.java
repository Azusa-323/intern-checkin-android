package cn.local.intern;
class PolicyTest {
 public static void main(String[]args){
 String[] values={"正常(距离0.18km)","正常|（距离|150|m）","正常(距离0km)","不正常(距离0.18km)","异常(距离1km)","正常周数","定位失败|正常(距离0.18km)","定位中|正常(距离0.18km)","超出范围","未知","正常(距离km)","正常(距离0.18km)|异常周数"};
 for(int i=0;i<values.length;i++)if(Policy.normal(values[i])!=(i<3||i==11))throw new AssertionError(values[i]);
 if(!Policy.normal("其他单位|其他打卡点|正常（距离30m）|点击打卡"))throw new AssertionError("单位和打卡点不限");
 for(String page:new String[]{"定位异常|正常(距离10m)","点击打卡|定位异常","点击打卡"})
  if(Policy.normal(page))throw new AssertionError(page);
 System.out.println("PASS: "+(values.length+4));
 }
}
