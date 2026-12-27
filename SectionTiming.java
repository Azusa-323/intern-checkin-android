package cn.local.intern;

final class SectionTiming {
    private SectionTiming() {}

    static int duration(boolean opening, int height, int referenceHeight, float remaining) {
        if (remaining <= 0 || height <= 0 || referenceHeight <= 0) return 0;
        int base = opening ? 260 : 210;
        float ratio = (float) height / referenceHeight;
        // Keep the reference pace for short cards. Extra rows add progressively less time.
        float full = ratio <= 1f ? base * ratio :
                base + (opening ? 100 : 70) * (1f - 1f / ratio);
        return Math.max(1, Math.round(full * Math.min(1f, remaining)));
    }

    static float opacity(float fraction, int height, int referenceHeight) {
        // The first visible controls should be legible before a tall form finishes opening.
        float scale = referenceHeight > 0 ? Math.max(1f, (float)height / referenceHeight) : 1f;
        return Math.min(1f, fraction * 1.6f * scale);
    }
}
