package com.pregunta.especial.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class UiKit {
    private final Context context;

    public UiKit(Context context) {
        this.context = context;
    }

    public TextView text(String value, int sp, boolean bold, int color) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setIncludeFontPadding(false);
        view.setFontFeatureSettings("kern");
        view.setTypeface(Typeface.create("casual", bold ? Typeface.BOLD : Typeface.NORMAL));
        view.setLineSpacing(dp(3), 1.0f);
        return view;
    }

    public TextView pill(String value, int color) {
        TextView pill = text(value.toUpperCase(), 12, true, color);
        pill.setGravity(Gravity.CENTER);
        pill.setLetterSpacing(0.03f);
        pill.setPadding(dp(8), 0, dp(8), 0);
        pill.setBackground(doodle(Color.rgb(255, 252, 246), washFor(color), AppColors.INK, 2, 18));
        return pill;
    }

    public Button primaryButton(String label) {
        Button button = new Button(context);
        button.setText(label);
        button.setTextColor(AppColors.INK);
        button.setTextSize(14);
        button.setAllCaps(false);
        button.setTypeface(Typeface.create("casual", Typeface.BOLD));
        button.setBackground(buttonBackground(Color.rgb(255, 186, 201), Color.rgb(255, 229, 216)));
        button.setMinHeight(dp(46));
        button.setPadding(dp(12), 0, dp(12), 0);
        button.setElevation(dp(3));
        button.setStateListAnimator(null);
        return button;
    }

    public Button secondaryButton(String label) {
        Button button = primaryButton(label);
        button.setTextColor(AppColors.INK);
        button.setBackground(buttonBackground(Color.rgb(255, 252, 246), Color.rgb(235, 248, 242)));
        button.setElevation(dp(3));
        return button;
    }

    public LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    public LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(118), dp(46));
        params.setMargins(dp(5), dp(5), dp(5), dp(5));
        return params;
    }

    public LinearLayout.LayoutParams wideButtonParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(46));
        params.setMargins(0, dp(8), 0, dp(5));
        return params;
    }

    public GradientDrawable round(int fill, int stroke, int strokeDp, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) drawable.setStroke(dp(strokeDp), stroke);
        return drawable;
    }

    public Drawable gradientRound(int start, int end, int stroke, int strokeDp, int radiusDp) {
        return doodle(start, end, AppColors.INK, Math.max(2, strokeDp + 1), radiusDp);
    }

    public Drawable doodle(int fill, int wash, int stroke, int strokeDp, int radiusDp) {
        return new DoodleDrawable(fill, wash, stroke, dp(strokeDp), dp(radiusDp));
    }

    private StateListDrawable buttonBackground(int start, int wash) {
        StateListDrawable states = new StateListDrawable();
        Drawable pressed = doodle(darken(start), darken(wash), AppColors.INK, 3, 24);
        Drawable normal = doodle(start, wash, AppColors.INK, 3, 24);
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        states.addState(new int[]{}, normal);
        return states;
    }

    private int washFor(int color) {
        return Color.rgb(
                Math.min(255, Math.round(Color.red(color) * 0.45f + 255 * 0.55f)),
                Math.min(255, Math.round(Color.green(color) * 0.45f + 255 * 0.55f)),
                Math.min(255, Math.round(Color.blue(color) * 0.45f + 255 * 0.55f))
        );
    }

    private int darken(int color) {
        return Color.rgb(
                Math.max(0, Math.round(Color.red(color) * 0.9f)),
                Math.max(0, Math.round(Color.green(color) * 0.9f)),
                Math.max(0, Math.round(Color.blue(color) * 0.9f))
        );
    }

    public int dp(int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public int percent(int base, int value) {
        return Math.round(base * (value / 100f));
    }
}
