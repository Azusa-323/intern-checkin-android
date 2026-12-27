package cn.local.intern;
class PlanTest {
 public static void main(String[] args){
 long[][] cases={{0,0,0,1000},{1000,0,0,1500},{1200,2500,0,2500},{0,2500,0,2500},{1000,0,1,9000},{4000,0,0,9000},{3999,0,0,4000},{2000,6000,0,4000}};
 for(long[] v:cases)if(Plan.next(v[0],1000,4000,9000,v[1],v[2]==1)!=v[3])throw new AssertionError();
 System.out.println("Schedule tests PASS: "+cases.length);
 }
}