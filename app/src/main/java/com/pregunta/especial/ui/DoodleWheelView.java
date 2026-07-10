package com.pregunta.especial.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

public class DoodleWheelView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float angle;

    public DoodleWheelView(Context context) {
        super(context);
        paint.setDither(true);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        setWillNotDraw(false);
    }

    public void spin() {
        animate().rotationBy(360).setDuration(520).start();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), dp(124));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = dp(62);
        float r = dp(48);
        int[] colors = {
                AppColors.ROSE,
                AppColors.GOLD,
                AppColors.TEAL,
                AppColors.CORAL,
                Color.rgb(171, 220, 124),
                Color.rgb(255, 218, 230)
        };

        paint.setStyle(Paint.Style.FILL);
        RectF oval = new RectF(cx - r, cy - r, cx + r, cy + r);
        paint.setColor(Color.argb(42, 45, 38, 44));
        canvas.drawOval(new RectF(oval.left + dp(4), oval.top + dp(7), oval.right + dp(4), oval.bottom + dp(7)), paint);
        for (int i = 0; i < colors.length; i++) {
            paint.setColor(colors[i]);
            canvas.drawArc(oval, -90 + i * 60, 60, true, paint);
            paint.setColor(Color.argb(42, 255, 255, 255));
            canvas.drawArc(new RectF(cx - r * 0.78f, cy - r * 0.78f, cx + r * 0.78f, cy + r * 0.78f), -85 + i * 60, 32, true, paint);
        }

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(dp(4));
        paint.setColor(AppColors.INK);
        canvas.drawOval(oval, paint);
        paint.setStrokeWidth(dp(2));
        paint.setColor(Color.argb(130, 82, 72, 62));
        canvas.drawOval(new RectF(cx - r + dp(4), cy - r + dp(3), cx + r - dp(3), cy + r - dp(4)), paint);
        paint.setStrokeWidth(dp(4));
        paint.setColor(AppColors.INK);
        for (int i = 0; i < colors.length; i++) {
            double a = Math.toRadians(-90 + i * 60);
            canvas.drawLine(cx, cy, cx + (float) Math.cos(a) * r, cy + (float) Math.sin(a) * r, paint);
        }

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(255, 252, 246));
        canvas.drawCircle(cx, cy, dp(13), paint);
        paint.setColor(Color.argb(92, 255, 224, 234));
        canvas.drawCircle(cx - dp(3), cy - dp(3), dp(6), paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(3));
        paint.setColor(AppColors.INK);
        canvas.drawCircle(cx, cy, dp(13), paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(AppColors.INK);
        Path pointer = new Path();
        pointer.moveTo(cx, cy - r - dp(18));
        pointer.lineTo(cx - dp(10), cy - r + dp(2));
        pointer.lineTo(cx + dp(10), cy - r + dp(2));
        pointer.close();
        canvas.drawPath(pointer, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        paint.setColor(Color.argb(145, 255, 255, 255));
        canvas.drawLine(cx - dp(2), cy - r - dp(10), cx + dp(3), cy - r + dp(1), paint);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
