package com.pregunta.especial.ui;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

public final class Animations {
    private Animations() {
    }

    public static void pop(View view) {
        AnimatorSet set = new AnimatorSet();
        set.playTogether(
                ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, 1.06f, 1f),
                ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, 1.06f, 1f)
        );
        set.setDuration(260);
        set.setInterpolator(new AccelerateDecelerateInterpolator());
        set.start();
    }

    public static void shake(View view) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, View.TRANSLATION_X, 0, -12, 12, -8, 8, 0);
        animator.setDuration(320);
        animator.start();
    }

    public static void pulse(View view) {
        ObjectAnimator sx = ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, 1.08f, 1f);
        ObjectAnimator sy = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, 1.08f, 1f);
        sx.setRepeatCount(ObjectAnimator.INFINITE);
        sy.setRepeatCount(ObjectAnimator.INFINITE);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(sx, sy);
        set.setDuration(1300);
        set.start();
    }
}
