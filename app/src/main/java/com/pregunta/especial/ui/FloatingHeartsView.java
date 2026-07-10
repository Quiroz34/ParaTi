package com.pregunta.especial.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

import java.util.Random;

public class FloatingHeartsView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random(17);
    private final float[] xs = new float[20];
    private final float[] ys = new float[20];
    private final float[] sizes = new float[20];
    private final int[] colors = new int[20];
    private final float[] blades = new float[60];
    private final long startedAt = System.currentTimeMillis();

    public FloatingHeartsView(Context context) {
        super(context);
        paint.setDither(true);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        setWillNotDraw(false);
        int[] palette = {AppColors.ROSE, AppColors.CORAL, AppColors.GOLD};
        for (int i = 0; i < xs.length; i++) {
            xs[i] = random.nextFloat();
            ys[i] = 0.12f + random.nextFloat() * 0.62f;
            sizes[i] = 7 + random.nextInt(14);
            colors[i] = palette[random.nextInt(palette.length)];
        }
        for (int i = 0; i < blades.length; i++) blades[i] = random.nextFloat();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float t = (System.currentTimeMillis() - startedAt) / 1000f;
        canvas.drawColor(Color.rgb(255, 252, 246));

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(255, 236, 206));
        canvas.drawCircle(getWidth() * 0.84f, getHeight() * 0.10f, dp(28), paint);
        paint.setColor(Color.rgb(255, 246, 228));
        canvas.drawCircle(getWidth() * 0.84f, getHeight() * 0.10f, dp(18), paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        paint.setColor(Color.argb(70, 178, 139, 80));
        canvas.drawCircle(getWidth() * 0.84f, getHeight() * 0.10f, dp(29), paint);

        paint.setColor(Color.argb(65, 255, 203, 216));
        canvas.drawOval(new RectF(-dp(42), getHeight() * 0.10f, getWidth() * 0.58f, getHeight() * 0.35f), paint);
        paint.setColor(Color.argb(58, 205, 238, 231));
        canvas.drawOval(new RectF(getWidth() * 0.42f, getHeight() * 0.18f, getWidth() + dp(48), getHeight() * 0.43f), paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(239, 248, 222));
        Path hill = new Path();
        hill.moveTo(0, getHeight() * 0.76f);
        hill.cubicTo(getWidth() * 0.25f, getHeight() * 0.66f, getWidth() * 0.55f, getHeight() * 0.88f, getWidth(), getHeight() * 0.72f);
        hill.lineTo(getWidth(), getHeight());
        hill.lineTo(0, getHeight());
        hill.close();
        canvas.drawPath(hill, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(dp(2));
        paint.setColor(Color.argb(58, 87, 139, 61));
        for (int i = 0; i < 5; i++) {
            float y = getHeight() * (0.80f + i * 0.035f);
            canvas.drawLine(dp(16 + i * 10), y, getWidth() - dp(24 + i * 8), y + dp((i % 2) - 1), paint);
        }

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(Color.rgb(95, 145, 58));
        for (int i = 0; i < blades.length; i++) {
            float x = blades[i] * getWidth();
            float base = getHeight() * (0.77f + (i % 4) * 0.045f);
            float h = dp(12 + (i % 5) * 5);
            canvas.drawLine(x, base, x + dp((i % 3) - 1) * 4, base - h, paint);
        }

        for (int i = 0; i < xs.length; i++) {
            float drift = (float) Math.sin(t * 0.7f + i) * dp(5);
            float bob = (float) Math.cos(t * 0.55f + i * 1.7f) * dp(4);
            drawFlower(canvas, xs[i] * getWidth() + drift, ys[i] * getHeight() + bob, sizes[i], colors[i]);
        }

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(58, 201, 59, 99));
        for (int i = 0; i < 10; i++) {
            float x = ((i * 0.137f + t * 0.018f) % 1f) * getWidth();
            float y = (0.10f + ((i * 0.097f + t * 0.025f) % 0.56f)) * getHeight();
            drawTinyHeart(canvas, x, y, dp(4));
        }

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        paint.setColor(Color.rgb(82, 72, 62));
        paint.setAlpha(68);
        canvas.drawArc(new RectF(getWidth() * 0.20f, getHeight() * 0.81f, getWidth() * 0.78f, getHeight() * 1.10f), 200, 118, false, paint);
        paint.setAlpha(255);

        if (getWindowToken() != null) postInvalidateDelayed(180);
    }

    private void drawFlower(Canvas canvas, float x, float y, float size, int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(Color.rgb(75, 126, 62));
        Path stem = new Path();
        stem.moveTo(x, y + size);
        stem.cubicTo(x - size * 0.35f, y + size * 1.35f, x + size * 0.10f, y + size * 1.85f, x - size * 0.35f, y + size * 2.3f);
        canvas.drawPath(stem, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        for (int i = 0; i < 5; i++) {
            float a = 72f * i;
            double radians = Math.toRadians(a);
            drawPetal(canvas, x + (float) Math.cos(radians) * size * 0.42f, y + (float) Math.sin(radians) * size * 0.42f, size * 0.25f, size * 0.52f, a + 90f, color);
        }
        paint.setColor(Color.rgb(53, 45, 45));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        canvas.drawCircle(x, y, size * 0.78f, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(255, 226, 119));
        canvas.drawCircle(x, y, size * 0.28f, paint);
        paint.setColor(Color.argb(88, 255, 255, 255));
        canvas.drawCircle(x - size * 0.10f, y - size * 0.12f, size * 0.10f, paint);
    }

    private void drawPetal(Canvas canvas, float x, float y, float w, float h, float angle, int color) {
        canvas.save();
        canvas.rotate(angle, x, y);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        Path petal = new Path();
        petal.moveTo(x, y - h);
        petal.cubicTo(x - w, y - h * 0.55f, x - w * 0.8f, y + h * 0.35f, x, y + h);
        petal.cubicTo(x + w * 0.8f, y + h * 0.35f, x + w, y - h * 0.55f, x, y - h);
        petal.close();
        canvas.drawPath(petal, paint);
        canvas.restore();
    }

    private void drawTinyHeart(Canvas canvas, float x, float y, float size) {
        Path heart = new Path();
        heart.moveTo(x, y + size);
        heart.cubicTo(x - size * 1.45f, y + size * 0.22f, x - size, y - size, x - size * 0.35f, y - size);
        heart.cubicTo(x - size * 0.10f, y - size, x, y - size * 0.70f, x, y - size * 0.48f);
        heart.cubicTo(x, y - size * 0.70f, x + size * 0.10f, y - size, x + size * 0.35f, y - size);
        heart.cubicTo(x + size, y - size, x + size * 1.45f, y + size * 0.22f, x, y + size);
        heart.close();
        canvas.drawPath(heart, paint);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
