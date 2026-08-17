package com.pregunta.especial.ui;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import java.util.Random;

public class DoodleDrawable extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int fill;
    private final int wash;
    private final int stroke;
    private final float radius;
    private final float strokeWidth;
    private final Path path = new Path();
    private final Random random = new Random();

    public DoodleDrawable(int fill, int wash, int stroke, float strokeWidth, float radius) {
        this.fill = fill;
        this.wash = wash;
        this.stroke = stroke;
        this.strokeWidth = strokeWidth;
        this.radius = radius;
        paint.setDither(true);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.width() <= 0 || bounds.height() <= 0) return;

        RectF rect = new RectF(
                bounds.left + strokeWidth * 2f,
                bounds.top + strokeWidth * 2f,
                bounds.right - strokeWidth * 2f,
                bounds.bottom - strokeWidth * 2f
        );

        // 1. Graphite Shadow (Soft and diffuse)
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(25, 40, 35, 45));
        for (int i = 0; i < 3; i++) {
            canvas.save();
            canvas.translate(strokeWidth * (1.5f + i * 0.5f), strokeWidth * (2.0f + i * 0.8f));
            buildWobblyRect(rect, i * 2f, 1.2f + i * 0.3f);
            canvas.drawPath(path, paint);
            canvas.restore();
        }

        // 2. Main Watercolor Fill
        paint.setColor(fill);
        paint.setAlpha(255);
        buildWobblyRect(rect, 0f, 1.0f);
        canvas.drawPath(path, paint);

        // 3. Watercolor Blotches (Organics lavados de color)
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(wash);
        
        // Main wash layer
        paint.setAlpha(60);
        canvas.drawOval(new RectF(
                rect.left + rect.width() * 0.1f,
                rect.top + rect.height() * 0.15f,
                rect.right - rect.width() * 0.05f,
                rect.bottom - rect.height() * 0.1f
        ), paint);

        // Secondary deeper wash
        paint.setAlpha(40);
        canvas.drawOval(new RectF(
                rect.left + rect.width() * 0.4f,
                rect.top + rect.height() * 0.05f,
                rect.right - rect.width() * 0.1f,
                rect.bottom - rect.height() * 0.4f
        ), paint);

        // Highlights (Paper shine)
        paint.setColor(Color.WHITE);
        paint.setAlpha(70);
        canvas.drawOval(new RectF(
                rect.left + rect.width() * 0.15f,
                rect.top + rect.height() * 0.12f,
                rect.left + rect.width() * 0.55f,
                rect.top + rect.height() * 0.35f
        ), paint);

        // 4. Paper Texture / Fiber effect
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(stroke);
        paint.setAlpha(15);
        paint.setStrokeWidth(1f);
        float stripeGap = Math.max(8f, radius * 0.3f);
        for (float x = rect.left - rect.height(); x < rect.right; x += stripeGap) {
            canvas.drawLine(x, rect.bottom - 2, x + rect.height() * 0.8f, rect.top + 2, paint);
        }

        // 5. Natural Ink Stroke (Variable thickness simulation)
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(stroke);
        paint.setAlpha(255);
        
        // Base stroke
        paint.setStrokeWidth(strokeWidth);
        buildWobblyRect(rect, 0f, 1.0f);
        canvas.drawPath(path, paint);

        // "Over-inked" areas (double stroke in parts)
        paint.setStrokeWidth(strokeWidth * 0.6f);
        paint.setAlpha(180);
        buildWobblyRect(rect, 0.5f, 1.1f);
        canvas.drawPath(path, paint);
        
        // Inner artistic line
        paint.setAlpha(90);
        paint.setStrokeWidth(strokeWidth * 0.4f);
        buildWobblyRect(rect, strokeWidth * 1.5f, 0.8f);
        canvas.drawPath(path, paint);
    }

    private void buildWobblyRect(RectF rect, float inset, float intensity) {
        float l = rect.left + inset;
        float t = rect.top + inset;
        float r = rect.right - inset;
        float b = rect.bottom - inset;
        float rad = Math.max(4f, radius - inset);
        float w = strokeWidth * intensity;

        path.reset();
        path.moveTo(l + rad, t);
        
        // Top edge
        path.cubicTo(l + rad + (r-l)*0.3f, t - w*0.4f, l + rad + (r-l)*0.6f, t + w*0.3f, r - rad, t);
        // Top-right corner
        path.quadTo(r + w*0.5f, t + w*0.2f, r, t + rad);
        // Right edge
        path.cubicTo(r + w*0.3f, t + rad + (b-t)*0.3f, r - w*0.4f, t + rad + (b-t)*0.6f, r, b - rad);
        // Bottom-right corner
        path.quadTo(r + w*0.2f, b + w*0.5f, r - rad, b);
        // Bottom edge
        path.cubicTo(r - rad - (r-l)*0.3f, b + w*0.4f, r - rad - (r-l)*0.6f, b - w*0.3f, l + rad, b);
        // Bottom-left corner
        path.quadTo(l - w*0.5f, b + w*0.2f, l, b - rad);
        // Left edge
        path.cubicTo(l - w*0.3f, b - rad - (b-t)*0.3f, l + w*0.4f, b - rad - (b-t)*0.6f, l, t + rad);
        // Top-left corner
        path.quadTo(l - w*0.2f, t - w*0.5f, l + rad, t);
        
        path.close();
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
