package cn.local.intern;

final class SectionTiming {
    private SectionTiming() {}

    static int duration(boolean opening, int height, int referenceHeight, float remaining) {
        int base = opening ? 260 : 210;
        if (remaining <= 0 || height <= 0 || referenceHeight <= 0) return 0;
        return Math.max(1, Math.round(base * remaining * height / referenceHeight));
    }
}
