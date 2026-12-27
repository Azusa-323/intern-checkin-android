package cn.local.intern;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

final class SectionBody extends LinearLayout {
    private final View arrow;
    private final TextView action;
    private final View header;
    private final String title;
    private ValueAnimator motion;
    private boolean expanded;
    private float fraction;

    SectionBody(Context context, String title, View header, TextView action, View arrow) {
        super(context);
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
        if (fraction < 1f)
            setMeasuredDimension(getMeasuredWidth(), Math.round(getMeasuredHeight() * fraction));
    }

    private void render(float value) {
        fraction = value;
        arrow.setRotation(180f * value);
        setAlpha(Math.min(1f, value * 1.6f));
        requestLayout();
    }

    private void settle() {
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
        if (!header.isLaidOut() || !ValueAnimator.areAnimatorsEnabled() || target == fraction) {
            settle();
            return;
        }
        setVisibility(VISIBLE);
        render(fraction);
        motion = ValueAnimator.ofFloat(fraction, target);
        motion.setDuration(Math.max(70, Math.round((open ? 260 : 210) * Math.abs(target - fraction))));
        motion.setInterpolator(new PathInterpolator(0.25f, 0f, 0.2f, 1f));
        motion.addUpdateListener(a -> render((float)a.getAnimatedValue()));
        motion.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                motion = null;
                settle();
            }
        });
        motion.start();
    }

    @Override protected void onDetachedFromWindow() {
        stopMotion();
        settle();
        super.onDetachedFromWindow();
    }
}
