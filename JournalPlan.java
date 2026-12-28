package cn.local.intern;

import java.time.*;

final class JournalPlan {
 static LocalDate monday(LocalDate date) {
  return date.with(DayOfWeek.MONDAY);
 }
 static boolean follow(boolean enabled,boolean simulated,boolean editing,String state){
  return enabled&&!simulated&&!editing&&state.isEmpty();
 }
 static String range(LocalDate start) {
  return start + "至" + start.plusDays(6);
 }
 static boolean verified(boolean previous,boolean scrolled,boolean present,boolean matches){
  return present?matches:previous&&scrolled;
 }
 static final int SHOW=0, FORWARD=1, SWIPE=2, STOP=3;
 static int scrollAction(int attempt,boolean button,boolean container){
  if(attempt>=6)return STOP;
  if(attempt==0&&button)return SHOW;
  if(attempt<=1&&container)return FORWARD;
  return SWIPE;
 }
 static boolean success(String message) {
  return duplicate(message)||message.matches("(本周)?(周志)?(提交成功|已成功提交|已提交|已经提交|提交成功了)[！!。]?");
 }
 static boolean duplicate(String message){
  return message.replace("|","").matches(".*本周周志(已经|已)提交[，,。]?请勿重复提交.*");

 }
}
