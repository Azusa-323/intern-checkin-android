package cn.local.intern;
class PolicyTest {
 public static void main(String[]args){
 String[] values={"正常(距离0.18km)","正常|（距离|150|m）","正常(距离0km)","不正常(距离0.18km)","异常(距离1km)","正常周数","定位失败|正常(距离0.18km)","定位中|正常(距离0.18km)","超出范围","未知","正常(距离km)","正常(距离0.18km)|异常周数"};
 for(int i=0;i<values.length;i++)if(Policy.normal(values[i])!=(i<3||i==11))throw new AssertionError(values[i]);
 System.out.println("PASS: "+values.length);
 }
}
