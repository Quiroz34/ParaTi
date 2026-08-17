package com.pregunta.especial.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

public class BirthdayFireworksView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final long startedAt = System.currentTimeMillis();

    public BirthdayFireworksView(Context context) {
        super(context);
        paint.setDither(true);
        setWillNotDraw(false);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), dp(92));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (getWidth() <= 0 || getHeight() <= 0) return;
        
        float t = ((System.currentTimeMillis() - startedAt) % 1800L) / 1800f;
        drawBurst(canvas, getWidth() * 0.25f, dp(38), dp(24), AppColors.ROSE, t);
        drawBurst(canvas, getWidth() * 0.70f, dp(34), dp(28), AppColors.GOLD, (t + 0.35f) % 1f);
        drawBurst(canvas, getWidth() * 0.48f, dp(58), dp(20), AppColors.TEAL, (t + 0.65f) % 1f);
        if (getWindowToken() != null) postInvalidateDelayed(120);
    }

    private void drawBurst(Canvas canvas, float cx, float cy, float radius, int color, float progress) {
        float grow = 0.35f + progress * 0.85f;
        int alpha = Math.max(30, 220 - Math.round(progress * 180));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(dp(3));
        paint.setColor(color);
        paint.setAlpha(alpha);
        for (int i = 0; i < 12; i++) {
            double angle = Math.PI * 2 * i / 12.0;
            float inner = radius * 0.30f * grow;
            float outer = radius * grow;
            float wobble = (i % 2 == 0 ? dp(3) : -dp(2)) * progress;
            canvas.drawLine(
                    cx + (float) Math.cos(angle) * inner,
                    cy + (float) Math.sin(angle) * inner,
                    cx + (float) Math.cos(angle) * outer + wobble,
                    cy + (float) Math.sin(angle) * outer - wobble * 0.45f,
                    paint
            );
            paint.setStrokeWidth(dp(1));
            paint.setAlpha(Math.max(18, alpha / 2));
            float sparkle = radius * (0.68f + (i % 3) * 0.12f) * grow;
            canvas.drawCircle(cx + (float) Math.cos(angle + 0.18f) * sparkle, cy + (float) Math.sin(angle + 0.18f) * sparkle, dp(2), paint);
            paint.setStrokeWidth(dp(3));
            paint.setAlpha(alpha);
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setAlpha(Math.min(255, alpha + 20));
        canvas.drawCircle(cx, cy, dp(4), paint);
        paint.setColor(Color.argb(Math.min(255, alpha + 35), 255, 255, 255));
        canvas.drawCircle(cx - dp(1), cy - dp(1), dp(2), paint);
        paint.setAlpha(255);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
