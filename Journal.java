package cn.local.intern;

import android.app.*;
import android.content.*;
import java.time.*;
import java.util.Random;
import static cn.local.intern.Wake.*;

final class Journal {
 static boolean editing;
 static final String ACTION="cn.local.intern.JOURNAL";
 static final String PENDING="待核实", DONE="已提交";
 static LocalDate week(){return JournalPlan.monday(LocalDate.now());}
 static String key(LocalDate week){return "journal."+week;}
 static String stateFor(SharedPreferences a){return a.getString(key(week()),"");}
 static String draft(SharedPreferences a,LocalDate week){
  if(week.toString().equals(a.getString("draftWeek","")))return a.getString("draft","");
  String text=JournalText.draw(new Random());
  save(a,week,text);
  return text;
 }
 static String fresh(SharedPreferences a,String current){
  return JournalText.draw(new Random(),a.getString("lastJournal",""),a.getString("draft",""),current);
 }
 static void save(SharedPreferences a,LocalDate week,String text){
  a.edit().putString("draftWeek",week.toString()).putString("draft",text).apply();
 }
 static boolean follows(SharedPreferences a){
  return a.getBoolean("journalFollow",true);
 }
 static void cancelLegacyAlarm(Context c){
  PendingIntent old=PendingIntent.getBroadcast(c,18,new Intent(c,Wake.class).setAction(ACTION),
    PendingIntent.FLAG_NO_CREATE|PendingIntent.FLAG_IMMUTABLE);
  if(old!=null){
   c.getSystemService(AlarmManager.class).cancel(old);
   old.cancel();
  }
 }
}
