package cn.local.intern;
final class Plan {
 static final int NONE=0,WAIT=1,ASK=2,RUN=3;
 static int action(long now,long target,long end,boolean locked,boolean pending,boolean unlock,boolean busy){
 if(target<=0||now<target||now>=end||busy)return NONE;
 if(locked)return WAIT;
 if(pending||unlock||now-target>10000)return ASK;
 return RUN;
 }
 static long next(long now,long start,long end,long tomorrow,long retry,boolean finished){
 if(finished||now>=end)return tomorrow;
 if(now<start)return Math.min(end,Math.max(start,retry));
 return Math.min(end,Math.max(now+500,retry));
 }
}