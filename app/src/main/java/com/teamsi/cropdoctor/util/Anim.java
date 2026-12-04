package com.teamsi.cropdoctor.util;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AnimationUtils;
import android.view.animation.Interpolator;
import android.widget.TextView;
import com.teamsi.cropdoctor.R;

public final class Anim {
    private Anim() {}

    private static Interpolator easeOut(View v) {
        return AnimationUtils.loadInterpolator(v.getContext(), R.interpolator.cd_ease_out);
    }

    public static void fadeUp(View v, long delayMs) {
        float distance = 12f * v.getResources().getDisplayMetrics().density;
        v.setAlpha(0f);
        v.setTranslationY(distance);
        v.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delayMs)
                .setDuration(280)
                .setInterpolator(easeOut(v))
                .start();
    }

    public static void stagger(long startDelayMs, long stepMs, View... views) {
        long delay = startDelayMs;
        for (View v : views) {
            if (v == null) continue;
            fadeUp(v, delay);
            delay += stepMs;
        }
    }

    public static void pressable(View v) {
        final Interpolator ease = easeOut(v);
        v.setOnTouchListener((view, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (!view.isEnabled()) break;
                    view.animate().scaleX(0.97f).scaleY(0.97f)
                            .setDuration(100).setInterpolator(ease).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    view.animate().scaleX(1f).scaleY(1f)
                            .setDuration(160).setInterpolator(ease).start();
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    public static ObjectAnimator floatLoop(View v, float distanceDp) {
        float px = distanceDp * v.getResources().getDisplayMetrics().density;
        ObjectAnimator a = ObjectAnimator.ofFloat(v, View.TRANSLATION_Y, -px, px);
        a.setDuration(3200);
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.setRepeatMode(ValueAnimator.REVERSE);
        a.setInterpolator(new AccelerateDecelerateInterpolator());
        a.start();
        return a;
    }

    public static ObjectAnimator pulse(View v, float toScale) {
        PropertyValuesHolder sx = PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, toScale);
        PropertyValuesHolder sy = PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, toScale);
        ObjectAnimator a = ObjectAnimator.ofPropertyValuesHolder(v, sx, sy);
        a.setDuration(1600);
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.setRepeatMode(ValueAnimator.REVERSE);
        a.setInterpolator(new AccelerateDecelerateInterpolator());
        a.start();
        return a;
    }

    public static void countUp(TextView tv, int target) {
        ValueAnimator a = ValueAnimator.ofInt(0, target);
        a.setDuration(800);
        a.setInterpolator(AnimationUtils.loadInterpolator(tv.getContext(), R.interpolator.cd_ease_out));
        a.addUpdateListener(anim -> tv.setText(anim.getAnimatedValue() + "%"));
        a.start();
    }

    public static void cancel(android.animation.Animator... animators) {
        for (android.animation.Animator a : animators) {
            if (a != null) a.cancel();
        }
    }
}
