package cn.local.intern;

import android.graphics.Rect;
import android.graphics.Path;
import android.accessibilityservice.GestureDescription;
import android.os.Bundle;
import android.view.accessibility.AccessibilityNodeInfo;
import java.time.LocalDate;
import static android.view.accessibility.AccessibilityNodeInfo.*;
import static cn.local.intern.Wake.*;

final class JournalRun {
 final Helper h;
 final LocalDate week=Journal.week();
 final String key=Journal.key(week);
 final String draft;
 boolean sent,filled,verified,scrolled,blurred;
 int formWindow;
 final String previous;
 int scrolls,visits,tabAttempts;
 AccessibilityNodeInfo field,scroll,submit;
 boolean range,wrongWeek;

 JournalRun(Helper h,String text){
  this.h=h;
  draft=text;
  previous=week.toString().equals(h.a.getString("filledWeek",""))?h.a.getString("filledJournal",""):"";
  h.a.edit().putString("lastJournal",text).apply();
 }
 void finish(String reason){
  String state=h.a.getString(key,"");
  if(sent&&!Journal.DONE.equals(state))reason="提交结果待核实，请查看历史周志，本周暂停重试";
  else if(state.isEmpty())reason+="，尚未点击提交";
  h.clear();
  schedule(h);
  tell(h,"周志 · "+reason);
 }
 void done(){
  h.a.edit().putString(key,Journal.DONE).commit();
  finish("本周已提交，跳过本周剩余时间");
 }
 static String clean(CharSequence s){return s==null?"":s.toString().replaceAll("\\s+","");}
 void inspect(AccessibilityNodeInfo n,int depth){
  if(n==null||depth>40||++visits>1600||n.isPassword())return;
  String text=clean(n.getText()),hint=clean(n.getHintText());
  for(String s:new String[]{text,clean(n.getContentDescription())}){
   if(s.contains(JournalPlan.range(week)))range=true;
   else if(s.matches(".*[0-9]{4}-[0-9]{2}-[0-9]{2}至[0-9]{4}-[0-9]{2}-[0-9]{2}.*"))wrongWeek=true;
   if(s.equals("提交周志")&&(submit==null||n.isVisibleToUser()))submit=n;
  }
  if(n.isScrollable()&&!n.isEditable()&&n.isVisibleToUser())scroll=n;
  if(n.isEditable()&&n.isEnabled()&&field==null){
   boolean match=(hint+text).contains("请详细描述本周的工作内容");
   if(match||text.equals(clean(draft))||(!previous.isEmpty()&&text.equals(clean(previous)))||underLabel(n))field=n;
  }
  for(int i=0;i<n.getChildCount();i++)inspect(n.getChild(i),depth+1);
 }
 boolean underLabel(AccessibilityNodeInfo n){
  AccessibilityNodeInfo label=h.nodes.get("工作写实");
  if(label==null)label=h.nodes.get("工作写实*");
  if(label==null||!n.isVisibleToUser())return false;
  Rect r=new Rect(),l=new Rect();
  n.getBoundsInScreen(r);label.getBoundsInScreen(l);
  return r.top>=l.bottom-8&&r.top-l.bottom<Ui.dp(h,48);
 }
 boolean inView(){
  if(submit==null||!submit.isVisibleToUser()||!h.nodes.containsKey("提交周志"))return false;
  Rect r=new Rect();
  submit.getBoundsInScreen(r);
  int height=h.getResources().getDisplayMetrics().heightPixels;
  return !r.isEmpty()&&r.centerY()>height*.12&&r.centerY()<height*.89;
 }
 void reveal(AccessibilityNodeInfo root){
  int action=JournalPlan.scrollAction(scrolls,submit!=null,scroll!=null);
  if(action==JournalPlan.STOP){h.waitFor("滚动后仍未找到提交周志按钮");return;}
  scrolls++;
  boolean moved=false;
  if(action==JournalPlan.SHOW)moved=submit.performAction(AccessibilityAction.ACTION_SHOW_ON_SCREEN.getId());
  if(action==JournalPlan.FORWARD)moved=scroll.performAction(ACTION_SCROLL_FORWARD);
  if(!moved){
   Rect bounds=new Rect();
   root.getBoundsInScreen(bounds);
   if(!bounds.intersect(0,0,h.getResources().getDisplayMetrics().widthPixels,
       h.getResources().getDisplayMetrics().heightPixels)){h.waitFor("无法确定周志页面范围");return;}
   // Swipe in the margin so the multiline editor does not consume the gesture.
   Path path=new Path();
   float x=bounds.left+bounds.width()*.045f;
   path.moveTo(x,bounds.top+bounds.height()*.77f);
   path.lineTo(x,bounds.top+bounds.height()*.29f);
   moved=h.dispatchGesture(new GestureDescription.Builder()
    .addStroke(new GestureDescription.StrokeDescription(path,0,380)).build(),null,null);
   action=JournalPlan.SWIPE;
  }
  scrolled|=moved;
  h.trace("查找提交周志 "+scrolls+"/6 · "+new String[]{"显示按钮","滚动容器","页面上滑"}[action]+(moved?"":"未执行"));
  h.later(850);
 }
 void step(AccessibilityNodeInfo root){
  if((sent||h.has("工作写实")||h.has("写周志"))&&JournalPlan.duplicate(h.page.toString())){done();return;}
  if(sent){
   for(String s:h.nodes.keySet())if(JournalPlan.success(s)){done();return;}
   h.waitFor("未识别到提交结果");return;
  }
  if(!week.equals(Journal.week())||!h.a.getString(key,"").isEmpty()||
     (!h.manual&&!Journal.follows(h.a))){finish("已停止");return;}
  if(h.has("写周志")&&(h.nodes.containsKey("本周已提交")||h.nodes.containsKey("本周周志已提交"))){done();return;}
  if(!filled&&!(h.has("写周志")&&h.has("历史周志"))){
   boolean navigation=h.has("首页")&&(h.has("打卡")||h.has("我的"));
   if(navigation&&tabAttempts<3&&(h.stage<3||now()-h.since>3000)
      &&(h.tap("实习周志")||h.tap("周志",tabAttempts==1))){
    tabAttempts++;
    h.trace("进入周志，等待写周志表单");h.next(3,1000);return;
   }
   if(h.stage==0&&h.tap("工作台")){h.next(1,1200);return;}
   if(h.stage<=1&&h.tap("学生实习")){h.next(2,1500);return;}
   h.waitFor("未找到写周志页面");return;
  }
  field=scroll=submit=null;range=wrongWeek=false;visits=0;
  inspect(root,0);
  if(wrongWeek){finish("周次不匹配，请检查当前周志");return;}
  if(!filled){
   if(!range||field==null){h.waitFor(!range?"未确认本周日期":"未识别工作写实输入框");return;}
   String value=clean(field.getText());
   if(!value.equals(clean(draft))){
    if(!value.isEmpty()&&!value.equals(clean(previous))&&!field.isShowingHintText()&&!value.startsWith("请详细描述本周的工作内容")){
     finish("工作写实已有内容，已保留原文");return;
    }
    Bundle args=new Bundle();
    args.putCharSequence(ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,draft);
    if(!field.performAction(ACTION_SET_TEXT,args)){finish("无法填写工作写实");return;}
   }
   h.a.edit().putString("filledWeek",week.toString()).putString("filledJournal",draft).apply();
   formWindow=root.getWindowId();
   filled=true;h.trace("已核对周次并填写工作写实");h.next(8,700);return;
  }
  if(root.getWindowId()!=formWindow){finish("周志窗口已切换");return;}
  boolean matches=field!=null&&clean(field.getText()).equals(clean(draft));
  verified=JournalPlan.verified(verified,scrolled,field!=null,matches);
  if(!verified){h.waitFor("无法核对填写内容");return;}
  boolean form=range||h.has("写周志")||h.has("写周志小贴士")||h.has("备注/问题");
  if(!form){h.waitFor("无法确认当前周志页面");return;}
  if(!inView()){
   if(!blurred&&field!=null&&field.isFocused()){
    field.performAction(ACTION_CLEAR_FOCUS);
    blurred=true;h.later(450);return;
   }
   reveal(root);return;
  }
  if(!submit.isEnabled()){h.waitFor("提交周志按钮不可用");return;}
  if(!h.a.edit().putString(key,Journal.PENDING).commit()){finish("无法保存提交状态");return;}
  sent=true;
  h.trace("内容核对通过，尝试提交周志");
  if(!h.tap("提交周志")){finish("点击未确认");return;}
  h.next(9,250);
 }
}
