package com.pregunta.especial.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class UiKit {
    private final Context context;
    private int accentColor = AppColors.ROSE;
    private int accentDarkColor = AppColors.ROSE_DARK;

    public UiKit(Context context) {
        this.context = context;
    }

    public void setTheme(boolean lilac) {
        this.accentColor = lilac ? AppColors.LILAC : AppColors.ROSE;
        this.accentDarkColor = lilac ? AppColors.LILAC_DARK : AppColors.ROSE_DARK;
    }

    public int getAccent() {
        return accentColor;
    }

    public TextView text(String value, int sp, boolean bold, int color) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setIncludeFontPadding(false);
        view.setFontFeatureSettings("kern");
        view.setTypeface(Typeface.create("sans-serif-rounded", bold ? Typeface.BOLD : Typeface.NORMAL));
        view.setLineSpacing(dp(2), 1.15f);
        view.setLetterSpacing(0.01f);
        return view;
    }

    public TextView pill(String value, int color) {
        TextView pill = text(value, 12, true, Color.WHITE);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(16), dp(6), dp(16), dp(6));
        pill.setBackground(round(color, 0, 0, 24));
        return pill;
    }

    public Button primaryButton(String label) {
        Button button = new Button(context);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setTextSize(17);
        button.setAllCaps(false);
        button.setIncludeFontPadding(false);
        button.setTypeface(Typeface.create("sans-serif-rounded", Typeface.BOLD));
        button.setBackground(jellyButton(accentColor, accentDarkColor));
        button.setMinHeight(dp(54));
        button.setPadding(dp(24), 0, dp(24), 0);
        button.setElevation(dp(8));
        button.setStateListAnimator(null);
        return button;
    }

    public Button secondaryButton(String label) {
        Button button = primaryButton(label);
        button.setTextColor(AppColors.INK);
        button.setElevation(dp(4));
        button.setBackground(jellyButton(Color.WHITE, Color.rgb(242, 242, 250)));
        return button;
    }

    public LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    public LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(56), 1f);
        params.setMargins(dp(8), dp(8), dp(8), dp(8));
        return params;
    }

    public LinearLayout.LayoutParams wideButtonParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        params.setMargins(0, dp(12), 0, dp(10));
        return params;
    }

    public GradientDrawable round(int fill, int stroke, int strokeDp, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) drawable.setStroke(dp(strokeDp), stroke);
        return drawable;
    }

    public Drawable windowFrame(int radiusDp) {
        GradientDrawable frame = new GradientDrawable();
        frame.setCornerRadius(dp(radiusDp));
        frame.setColor(Color.WHITE);
        frame.setStroke(dp(8), Color.rgb(240, 235, 230)); // Marco color crema/madera clara
        
        GradientDrawable innerShadow = new GradientDrawable();
        innerShadow.setCornerRadius(dp(radiusDp));
        innerShadow.setStroke(dp(2), Color.argb(30, 0, 0, 0)); // Sutil sombra interna
        
        Drawable[] layers = {frame, innerShadow};
        return new LayerDrawable(layers);
    }

    public Drawable elevatedCard(int color, int radiusDp) {
        GradientDrawable bg = round(color, 0, 0, radiusDp);
        GradientDrawable border = new GradientDrawable();
        border.setCornerRadius(dp(radiusDp));
        border.setStroke(dp(1), Color.argb(40, 0, 0, 0));
        
        Drawable[] layers = {bg, border};
        return new LayerDrawable(layers);
    }

    public Drawable glassCard(int radiusDp) {
        return gradientRound(AppColors.GLASS_WHITE, Color.argb(120, 255, 255, 255), 0, 0, radiusDp);
    }

    public Drawable gradientRound(int start, int end, int stroke, int strokeDp, int radiusDp) {
        GradientDrawable glass = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{start, end});
        glass.setCornerRadius(dp(radiusDp));
        
        GradientDrawable lightBorder = new GradientDrawable();
        lightBorder.setCornerRadius(dp(radiusDp));
        lightBorder.setStroke(dp(2), AppColors.GLASS_BORDER);
        
        Drawable[] layers = {glass, lightBorder};
        LayerDrawable ld = new LayerDrawable(layers);
        ld.setLayerInset(1, dp(1), dp(1), dp(1), dp(1));
        return ld;
    }

    private Drawable jellyButton(int topColor, int bottomColor) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, createJellyLayer(darken(topColor), darken(bottomColor), true));
        states.addState(new int[]{}, createJellyLayer(topColor, bottomColor, false));
        return states;
    }

    private Drawable createJellyLayer(int top, int bottom, boolean pressed) {
        GradientDrawable main = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{top, bottom});
        main.setCornerRadius(dp(28));
        
        GradientDrawable shine = new GradientDrawable();
        shine.setCornerRadius(dp(28));
        shine.setColor(Color.argb(pressed ? 20 : 80, 255, 255, 255));
        
        Drawable[] layers = {main, shine};
        LayerDrawable ld = new LayerDrawable(layers);
        if (!pressed) ld.setLayerInset(1, dp(6), dp(4), dp(6), dp(28));
        return ld;
    }

    private int darken(int color) {
        float[] hsv = new float[3]; Color.colorToHSV(color, hsv); hsv[2] *= 0.85f; return Color.HSVToColor(hsv);
    }

    public int dp(int value) { return Math.round(value * context.getResources().getDisplayMetrics().density); }
    public float dp(float value) { return value * context.getResources().getDisplayMetrics().density; }
    public int percent(int base, int value) { return Math.round(base * (value / 100f)); }
}
