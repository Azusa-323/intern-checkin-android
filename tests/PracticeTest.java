package cn.local.intern;
class PracticeTest {
 static int checks;
 static void check(boolean ok){if(!ok)throw new AssertionError(checks);checks++;}
 static void reject(int mask,String from,String to,String retry,String count){
  try{Practice.preview(true,mask,from,to,retry,count);throw new AssertionError();}
  catch(IllegalArgumentException e){check(!e.getMessage().isEmpty());}
 }
 public static void main(String[] args){
  String example=Practice.preview(true,31,"08：30","21:00","10","10");
  check(example.contains("周一至周五"));check(example.contains("08:30"));check(example.contains("10 秒"));
  check(Practice.preview(false,0,"08:30","21:00","10","10").contains("已关"));
  check(Practice.preview(true,127,"00:00","23:59","180","120").contains("每天"));
  reject(0,"08:30","21:00","10","10");
  reject(31,"bad","21:00","10","10");
  reject(31,"21:00","21:00","10","10");
  reject(31,"22:00","21:00","10","10");
  reject(31,"08:30","21:00","181","10");
  reject(31,"08:30","21:00","10","0");
  reject(31,"08:30","21:00","10","121");
  reject(31,"08:30","21:00","","10");
  System.out.println("Practice PASS: "+checks);
 }
}
