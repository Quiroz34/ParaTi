package com.pregunta.especial.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

public class MissionProgressView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int currentStep;
    private int totalSteps = 5;

    public MissionProgressView(Context context) {
        super(context);
        paint.setDither(true);
    }

    public void setProgress(int currentStep, int totalSteps) {
        this.currentStep = currentStep;
        this.totalSteps = totalSteps;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        setMeasuredDimension(width, dp(42));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float centerY = getHeight() / 2f;
        float left = dp(18);
        float right = getWidth() - dp(18);
        float gap = totalSteps <= 1 ? 0 : (right - left) / (totalSteps - 1);

        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(dp(3));
        paint.setColor(AppColors.INK);
        paint.setAlpha(95);
        canvas.drawLine(left, centerY, right, centerY, paint);

        paint.setAlpha(255);
        paint.setStrokeWidth(dp(5));
        paint.setColor(Color.rgb(130, 181, 73));
        float progressRight = left + gap * Math.max(0, Math.min(currentStep, totalSteps - 1));
        canvas.drawLine(left, centerY, progressRight, centerY, paint);
        paint.setStrokeWidth(dp(2));
        paint.setColor(Color.argb(110, 255, 255, 255));
        canvas.drawLine(left, centerY - dp(1), progressRight, centerY - dp(1), paint);

        for (int i = 0; i < totalSteps; i++) {
            float x = left + gap * i;
            boolean active = i <= currentStep;
            drawFlower(canvas, x, centerY + (i % 2 == 0 ? dp(1) : -dp(1)), active);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawFlower(Canvas canvas, float x, float y, boolean active) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(active ? AppColors.ROSE : 0xFFFFFCF6);
        float r = dp(active ? 5 : 4);
        int petalColor = paint.getColor();
        for (int i = 0; i < 5; i++) {
            float angle = i * 72f;
            double radians = Math.toRadians(angle);
            drawPetal(canvas, x + (float) Math.cos(radians) * r * 0.85f, y + (float) Math.sin(radians) * r * 0.85f, r * 0.72f, r * 1.15f, angle + 90f, petalColor);
        }
        paint.setColor(active ? AppColors.GOLD : 0xFFEFE2D7);
        canvas.drawCircle(x, y, dp(4), paint);
        if (active) {
            paint.setColor(Color.argb(95, 255, 255, 255));
            canvas.drawCircle(x - dp(1), y - dp(1), dp(2), paint);
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        paint.setColor(AppColors.INK);
        canvas.drawCircle(x, y, dp(11), paint);
    }

    private void drawPetal(Canvas canvas, float x, float y, float w, float h, float angle, int color) {
        canvas.save();
        canvas.rotate(angle, x, y);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        Path petal = new Path();
        petal.moveTo(x, y - h);
        petal.cubicTo(x - w, y - h * 0.45f, x - w, y + h * 0.45f, x, y + h);
        petal.cubicTo(x + w, y + h * 0.45f, x + w, y - h * 0.45f, x, y - h);
        petal.close();
        canvas.drawPath(petal, paint);
        canvas.restore();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
