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

public class DoodleDrawable extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int fill;
    private final int wash;
    private final int stroke;
    private final float radius;
    private final float strokeWidth;
    private final Path path = new Path();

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
        RectF rect = new RectF(
                bounds.left + strokeWidth * 1.5f,
                bounds.top + strokeWidth * 1.5f,
                bounds.right - strokeWidth * 1.5f,
                bounds.bottom - strokeWidth * 1.5f
        );

        buildWobblyRect(rect, 0f);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(38, 55, 38, 45));
        canvas.save();
        canvas.translate(strokeWidth * 1.8f, strokeWidth * 2.2f);
        canvas.drawPath(path, paint);
        canvas.restore();

        paint.setColor(fill);
        paint.setAlpha(255);
        canvas.drawPath(path, paint);

        paint.setColor(wash);
        paint.setAlpha(82);
        canvas.drawOval(new RectF(
                rect.left + rect.width() * 0.12f,
                rect.top + rect.height() * 0.10f,
                rect.right - rect.width() * 0.06f,
                rect.bottom - rect.height() * 0.18f
        ), paint);
        paint.setColor(Color.WHITE);
        paint.setAlpha(46);
        canvas.drawOval(new RectF(
                rect.left + rect.width() * 0.16f,
                rect.top + rect.height() * 0.12f,
                rect.left + rect.width() * 0.62f,
                rect.top + rect.height() * 0.44f
        ), paint);
        paint.setAlpha(44);
        paint.setColor(wash);
        canvas.drawCircle(rect.left + rect.width() * 0.72f, rect.top + rect.height() * 0.32f, rect.width() * 0.18f, paint);
        paint.setAlpha(255);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, strokeWidth * 0.36f));
        paint.setColor(stroke);
        paint.setAlpha(24);
        float stripeGap = Math.max(12f, radius * 0.42f);
        for (float x = rect.left - rect.height(); x < rect.right; x += stripeGap) {
            canvas.drawLine(x, rect.bottom - strokeWidth, x + rect.height() * 0.62f, rect.top + strokeWidth, paint);
        }
        paint.setAlpha(18);
        paint.setStrokeWidth(Math.max(1f, strokeWidth * 0.24f));
        for (float y = rect.top + stripeGap * 0.5f; y < rect.bottom; y += stripeGap * 0.85f) {
            canvas.drawLine(rect.left + strokeWidth, y, rect.right - strokeWidth, y + strokeWidth * 0.7f, paint);
        }
        paint.setAlpha(255);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(strokeWidth);
        paint.setColor(stroke);
        buildWobblyRect(rect, 0f);
        canvas.drawPath(path, paint);

        paint.setStrokeWidth(Math.max(1f, strokeWidth * 0.55f));
        paint.setAlpha(135);
        buildWobblyRect(rect, strokeWidth * 1.35f);
        canvas.drawPath(path, paint);
        paint.setAlpha(255);
    }

    private void buildWobblyRect(RectF rect, float inset) {
        float l = rect.left + inset;
        float t = rect.top + inset;
        float r = rect.right - inset;
        float b = rect.bottom - inset;
        float rad = Math.max(6f, radius - inset);
        float wiggle = Math.max(2f, strokeWidth * 0.75f);

        path.reset();
        path.moveTo(l + rad, t + wiggle);
        path.cubicTo(l + rad * 0.55f, t - wiggle, r - rad * 0.8f, t + wiggle, r - rad, t + wiggle * 0.5f);
        path.quadTo(r + wiggle, t + rad * 0.35f, r - wiggle * 0.3f, t + rad);
        path.cubicTo(r + wiggle, t + rad * 1.8f, r - wiggle, b - rad * 0.65f, r - wiggle * 0.2f, b - rad);
        path.quadTo(r - rad * 0.2f, b + wiggle, r - rad, b - wiggle * 0.1f);
        path.cubicTo(r - rad * 1.65f, b + wiggle, l + rad * 0.95f, b - wiggle, l + rad, b - wiggle * 0.2f);
        path.quadTo(l - wiggle, b - rad * 0.25f, l + wiggle * 0.2f, b - rad);
        path.cubicTo(l - wiggle, b - rad * 1.65f, l + wiggle, t + rad * 0.75f, l + wiggle * 0.2f, t + rad);
        path.quadTo(l + rad * 0.1f, t - wiggle, l + rad, t + wiggle);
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
