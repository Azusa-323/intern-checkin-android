package cn.local.intern;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.function.Supplier;

final class SectionBody extends LinearLayout {
    private final View arrow;
    private final TextView action;
    private final View header;
    private final String title;
    private final Supplier<SectionBody> reference;
    private static final PathInterpolator EASING = new PathInterpolator(0.25f, 0f, 0.2f, 1f);
    private static final PathInterpolator LONG_EASING = new PathInterpolator(0.28f, 0.05f, 0.3f, 1f);
    private int naturalHeight, referenceHeight;
    private ValueAnimator motion;
    private boolean expanded;
    private float fraction;

    SectionBody(Context context, String title, View header, TextView action, View arrow, Supplier<SectionBody> reference) {
        super(context);
        this.reference = reference;
        this.title = title;
        this.header = header;
        this.action = action;
        this.arrow = arrow;
        setOrientation(VERTICAL);
        setVisibility(GONE);
        header.setFocusable(true);
        header.setContentDescription(title + "，展开");
        header.setOnClickListener(v -> setExpanded(!expanded));
    }

    // Keep child layout stable while revealing the card from its top edge.
    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        super.onMeasure(widthSpec, heightSpec);
        naturalHeight = getMeasuredHeight();
        if (fraction < 1f)
            setMeasuredDimension(getMeasuredWidth(), Math.round(naturalHeight * fraction));
    }

    // A collapsed section has zero layout height. Measure its content at the actual card width.
    private int contentHeight(int width) {
        measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        return naturalHeight;
    }

    private void render(float value) {
        fraction = value;
        arrow.setRotation(180f * value);
        setAlpha(SectionTiming.opacity(value, naturalHeight, referenceHeight));
        requestLayout();
    }

    private void settleBody() {
        render(expanded ? 1f : 0f);
        setVisibility(expanded ? VISIBLE : GONE);
    }

    private void stopMotion() {
        if (motion == null) return;
        motion.removeAllListeners();
        motion.cancel();
        motion = null;
    }

    void setExpanded(boolean open) {
        if (expanded == open) return;
        stopMotion();
        expanded = open;
        action.setText(open ? "收起" : "展开");
        header.setContentDescription(title + (open ? "，收起" : "，展开"));
        if (!open && hasFocus()) clearFocus();
        float target = open ? 1f : 0f;
        int width = header.getWidth();
        if (width <= 0 || !ValueAnimator.areAnimatorsEnabled()) {
            settleBody();
            return;
        }

        int height = contentHeight(width);
        SectionBody baseline = reference.get();
        referenceHeight = baseline == this ? height : baseline.contentHeight(width);
        int duration = SectionTiming.duration(open, height, referenceHeight, Math.abs(target - fraction));
        if (duration == 0) {
            settleBody();
            return;
        }
        setVisibility(VISIBLE);
        render(fraction);
        motion = ValueAnimator.ofFloat(fraction, target);
        motion.setDuration(duration);
        motion.setInterpolator(height > referenceHeight * 1.5f ? LONG_EASING : EASING);
        motion.addUpdateListener(a -> render((float)a.getAnimatedValue()));
        motion.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                motion = null;
                settleBody();
            }
        });
        motion.start();
    }

    @Override protected void onDetachedFromWindow() {
        stopMotion();
        settleBody();
        super.onDetachedFromWindow();
    }
}
