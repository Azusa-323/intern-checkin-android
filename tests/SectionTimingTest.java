package cn.local.intern;

class SectionTimingTest {
    static int checks;
    static void check(boolean value) {
        if (!value) throw new AssertionError(checks);
        checks++;
    }
    public static void main(String[] args) {
        for (boolean open : new boolean[]{true, false}) {
            int base = open ? 260 : 210;
            for (int ref : new int[]{244, 488, 732, 995}) {
                check(SectionTiming.duration(open,ref,ref,1f)==base);
                check(SectionTiming.duration(open,ref,ref,0f)==0);
                check(SectionTiming.duration(open,ref,ref,0.5f)==base/2);
                for (int h : new int[]{130,244,336,500,810,1020,1830,2670}) {
                    for (float left : new float[]{0.1f,0.5f,0.75f,1f}) {
                        int ms=SectionTiming.duration(open,h,ref,left);
                        int full=SectionTiming.duration(open,h,ref,1f);
                        check(ms>0 && ms<=full);
                        check(Math.abs(ms-full*left)<=1);
                        if(h<=ref)check(Math.abs(ms-(double)base*h*left/ref)<=0.501);
                        else check(full>=base && full<=(open?360:280));
                    }
                }
            }
            check(SectionTiming.duration(open,1,1,1f)==base);
            check(SectionTiming.duration(open,732,244,1f)==(open?327:257));
            check(SectionTiming.duration(open,24400,244,1f)<=(open?360:280));
            int previous=0;
            for(int h=100;h<=2500;h+=20){
                int ms=SectionTiming.duration(open,h,244,1f);
                check(ms>=previous);
                previous=ms;
            }
            check(SectionTiming.duration(open,0,244,1f)==0);
        }
        check(SectionTiming.opacity(0f,732,244)==0f);
        check(SectionTiming.opacity(0.25f,732,244)==1f);
        check(SectionTiming.opacity(0.25f,244,244)==0.4f);
        check(SectionTiming.opacity(1f,244,244)==1f);
        System.out.println("Section timing PASS: "+checks);
    }
}
