package cn.local.intern;
final class Policy {
 static boolean normal(String text){
 String s=text.replace("|","").replace("（","(").replace("）",")").toLowerCase(java.util.Locale.ROOT);
 return !s.contains("定位异常")&&!s.contains("异常定位")&&!s.contains("定位中")&&!s.contains("定位失败")&&!s.contains("不正常")&&!s.contains("超出范围")&&s.matches(".*正常\\(距离[0-9]+(\\.[0-9]+)?k?m\\).*");
 }
}
