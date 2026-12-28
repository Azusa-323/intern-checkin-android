package cn.local.intern;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.widget.*;
import java.time.LocalDate;

import static cn.local.intern.Wake.*;

final class JournalPanel {
 final Main m;
 final SharedPreferences a;
 final TextView status;
 JournalPanel(Main m){
  this.m=m;a=m.a;
  m.section("实习周志");
  status=m.label("",15);
  Switch follow=m.toggle("打卡成功后自动提交周志","journalFollow");
  follow.setChecked(Journal.follows(a));
  follow.setOnCheckedChangeListener((v,on)->{
   a.edit().putBoolean("journalFollow",on).apply();
   refresh();
  });
  m.label("开关立即生效。每日计划或手动打卡成功后，自动提交本周周志。每周一重置，模拟打卡不会提交。",14);
  m.label("跟随打卡和立即提交都会重新抽取 5 段，避开上次使用的段落。请按实际工作修改。要使用编辑好的正文，请选「提交已存草稿」。",14);
  m.button("预览与编辑本周周志",()->preview());
  m.button("立即提交本周周志 · 换一组",()->confirmText(false));
  m.button("提交已存草稿",()->confirmText(true));
  m.button("核对本周状态",()->{
   LocalDate week=Journal.week();
   new AlertDialog.Builder(m).setTitle("请先查看企业微信的历史周志")
    .setItems(new String[]{"本周已提交","确认未提交，解除本周暂停"},(d,i)->{
     m.confirm(i==0?"标记后本周将跳过。":"解除后可手动提交，或在开启联动时随下次打卡提交。确认本周没有提交记录？",()->{
      if(busy()||!week.equals(Journal.week()))return;
      a.edit().putString(Journal.key(week),i==0?Journal.DONE:"").apply();
      log(m,"周志 · 人工核对"+(i==0?"已提交":"未提交"));
      refresh();
     });
    }).show();
  });
  refresh();
 }
 void confirmText(boolean saved){
  if(!available())return;
  LocalDate week=Journal.week();
  if(saved&&!week.toString().equals(a.getString("draftWeek",""))){
   m.dialog("暂无本周草稿","请先预览并保存本周周志。");return;
  }
  String text=saved?Journal.draft(a,week):Journal.fresh(a,"");
  m.confirm("确认本周尚未提交，并将以下内容提交至企业微信？\n\n"+text,()->{
   if(!available()||!week.equals(Journal.week()))return;
   if(Helper.live==null){m.dialog("无障碍未连接","请先开启无障碍服务");return;}
   Helper.live.startJournal(true,text);
  });
 }
 boolean busy(){
  if(Helper.live==null||!Helper.live.busy)return false;
  m.dialog("操作中","请等待当前任务结束");return true;
 }
 boolean available(){
  if(busy())return false;
  if(Journal.stateFor(a).isEmpty())return true;
  m.dialog("本周已暂停","请先查看历史周志，再核对本周状态。");return false;
 }
 void preview(){
  if(busy())return;
  Journal.editing=true;
  LocalDate week=Journal.week();
  EditText text=new EditText(m);
  text.setTextSize(16);text.setMaxLines(13);text.setMinLines(6);
  text.setText(Journal.draft(a,week));
  AlertDialog dialog=new AlertDialog.Builder(m).setTitle("本周工作写实").setView(text)
   .setNeutralButton("换一组",null).setPositiveButton("保存草稿",null).setNegativeButton("关闭",null).show();
  dialog.setOnDismissListener(d->{Journal.editing=false;});
  dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->text.setText(Journal.fresh(a,text.getText().toString())));
  dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
   String value=text.getText().toString().trim();
   if(value.isEmpty()||value.length()>2000){text.setError("请输入 1 至 2000 字");return;}
   if(!week.equals(Journal.week())){dialog.dismiss();return;}
   if(!available())return;
   Journal.save(a,week,value);dialog.dismiss();
   Toast.makeText(m,"本周草稿已保存",Toast.LENGTH_SHORT).show();
  });
 }
 void refresh(){
  String state=Journal.stateFor(a);
  String next=Journal.follows(a)?"跟随打卡已开":"跟随打卡已关";
  status.setText(JournalPlan.range(Journal.week())+"\n"+(state.isEmpty()?"本机暂无提交记录":Journal.DONE.equals(state)?"本周已提交 · 自动跳过":state+" · 本周暂停")+"\n"+next);
 }
}
