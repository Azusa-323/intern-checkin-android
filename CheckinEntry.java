package cn.local.intern;

// Only controls the navigation tab. Submission is handled separately by Helper.
final class CheckinEntry {
    static final int MAX_ATTEMPTS=3;
    static final long STABLE_MS=700, RETRY_MS=3000;
    private long visibleSince=-1, lastAttempt=-1;
    private int attempts;
    private boolean destinationSeen;

    int attempts(){return attempts;}

    boolean shouldTap(long elapsed, int stage, boolean home, boolean journal,
                      boolean bottomTab, boolean destinationMarker) {
        if(destinationMarker && attempts>0) destinationSeen=true;
        if(destinationMarker || destinationSeen || stage<0 || stage>3 || !home || !journal || !bottomTab){
            visibleSince=-1;
            return false;
        }
        if(visibleSince<0) visibleSince=elapsed;
        if(attempts>=MAX_ATTEMPTS || elapsed-visibleSince<STABLE_MS
                || (attempts>0 && elapsed-lastAttempt<RETRY_MS))return false;
        lastAttempt=elapsed;
        visibleSince=-1;
        attempts++;
        return true;
    }

    static boolean confirmed(boolean busy,boolean simulated,int stage,boolean success){
        return busy && !simulated && stage==7 && success;
    }
}
