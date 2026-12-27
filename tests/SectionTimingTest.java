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
                        check(Math.abs(ms-(double)base*h*left/ref)<=0.501);
                    }
                }
            }
            check(SectionTiming.duration(open,1,1,1f)==base);
            check(SectionTiming.duration(open,0,244,1f)==0);
        }
        System.out.println("Section timing PASS: "+checks);
    }
}
