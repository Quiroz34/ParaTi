package com.pregunta.especial.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

import java.util.Random;

public class FloatingHeartsView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random(17);
    private final float[] pX = new float[35];
    private final float[] pY = new float[35];
    private final float[] pSpeed = new float[35];
    private long startTime;
    private boolean lilacTheme = false;

    private LinearGradient skyGrad;
    private RadialGradient sunGlow;
    private final Path hillPath = new Path();
    private final Path heartPath = new Path();
    private final Path petalPath = new Path();

    public FloatingHeartsView(Context context) {
        super(context);
        paint.setDither(true);
        setWillNotDraw(false);
        startTime = System.currentTimeMillis();
        for (int i = 0; i < pX.length; i++) {
            pX[i] = random.nextFloat();
            pY[i] = random.nextFloat();
            pSpeed[i] = 0.02f + random.nextFloat() * 0.05f;
        }
    }

    public void setLilacTheme(boolean lilac) {
        this.lilacTheme = lilac;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            skyGrad = new LinearGradient(0, 0, 0, h,
                    new int[]{Color.rgb(255, 230, 240), Color.rgb(220, 240, 255)}, null, Shader.TileMode.CLAMP);
            
            float sunX = w * 0.85f;
            float sunY = h * 0.12f;
            sunGlow = new RadialGradient(sunX, sunY, dp(100),
                    new int[]{Color.argb(120, 255, 245, 200), Color.TRANSPARENT}, null, Shader.TileMode.CLAMP);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        float t = (System.currentTimeMillis() - startTime) / 1000f;

        // 1. Deep Gradient Sky
        if (skyGrad != null) {
            paint.setShader(skyGrad);
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);
        }

        // 2. Realistic Glowing Sun
        float sunX = w * 0.85f;
        float sunY = h * 0.12f;
        if (sunGlow != null) {
            paint.setShader(sunGlow);
            canvas.drawCircle(sunX, sunY, dp(100), paint);
            paint.setShader(null);
        }
        
        paint.setColor(Color.WHITE);
        paint.setAlpha(220);
        canvas.drawCircle(sunX, sunY, dp(28), paint);

        // 3. Layered Hills (Depth)
        drawHill(canvas, h * 0.70f, h * 0.08f, Color.rgb(230, 250, 220), 0.3f, t);
        drawHill(canvas, h * 0.80f, h * 0.12f, Color.rgb(210, 240, 210), 0.6f, t);
        drawHill(canvas, h * 0.88f, h * 0.15f, Color.rgb(180, 225, 175), 1.0f, t);

        // 4. Magic Particles (Floating light)
        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < pX.length; i++) {
            float x = (pX[i] * w + (float) Math.sin(t * 0.3f + i) * dp(40)) % w;
            float y = (pY[i] * h - (t * pSpeed[i] * h * 0.15f)) % h;
            if (y < 0) y += h;

            paint.setColor(Color.WHITE);
            paint.setAlpha(40 + (int)(Math.sin(t * 2 + i) * 30));
            canvas.drawCircle(x, y, dp(2 + i % 2), paint);
            
            // Halo
            paint.setAlpha(15);
            canvas.drawCircle(x, y, dp(7), paint);
        }

        // 5. Soft Premium Hearts or Petals
        for (int i = 0; i < 4; i++) {
            float hx = (0.2f + i * 0.2f) * w + (float)Math.sin(t * 0.5f + i) * dp(15);
            float hy = (0.7f + (i % 2) * 0.05f) * h + (float)Math.cos(t * 0.4f + i) * dp(20);
            if (lilacTheme) {
                drawLilacPetal(canvas, hx, hy, dp(15 + i));
            } else {
                drawJellyHeart(canvas, hx, hy, dp(15 + i), AppColors.ROSE);
            }
        }
        
        postInvalidateDelayed(32);
    }

    private void drawLilacPetal(Canvas canvas, float x, float y, float size) {
        petalPath.reset();
        petalPath.moveTo(x, y - size);
        petalPath.cubicTo(x + size, y - size, x + size, y + size, x, y + size);
        petalPath.cubicTo(x - size, y + size, x - size, y - size, x, y - size);
        petalPath.close();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(AppColors.LILAC);
        paint.setAlpha(180);
        canvas.drawPath(petalPath, paint);
        paint.setAlpha(255);
    }

    private void drawHill(Canvas canvas, float topY, float height, int color, float parallax, float t) {
        hillPath.reset();
        int w = getWidth();
        float offset = (float)Math.sin(t * 0.2f * parallax) * dp(10);
        
        hillPath.moveTo(0, getHeight());
        hillPath.lineTo(0, topY);
        hillPath.cubicTo(w * 0.3f, topY - height + offset, w * 0.7f, topY + height * 0.5f - offset, w, topY - height * 0.2f);
        hillPath.lineTo(w, getHeight());
        hillPath.close();

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawPath(hillPath, paint);
    }

    private void drawJellyHeart(Canvas canvas, float x, float y, float size, int color) {
        heartPath.reset();
        heartPath.moveTo(x, y + size * 1.3f);
        heartPath.cubicTo(x - size * 1.7f, y + size * 0.4f, x - size * 1.4f, y - size, x - size * 0.5f, y - size);
        heartPath.cubicTo(x - size * 0.15f, y - size, x, y - size * 0.8f, x, y - size * 0.5f);
        heartPath.cubicTo(x, y - size * 0.8f, x + size * 0.15f, y - size, x + size * 0.5f, y - size);
        heartPath.cubicTo(x + size * 1.4f, y - size, x + size * 1.7f, y + size * 0.4f, x, y + size * 1.3f);
        heartPath.close();

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawPath(heartPath, paint);
        
        // Inner Glow
        paint.setColor(Color.WHITE);
        paint.setAlpha(80);
        canvas.drawCircle(x - size * 0.4f, y - size * 0.4f, size * 0.3f, paint);
        paint.setAlpha(255);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
