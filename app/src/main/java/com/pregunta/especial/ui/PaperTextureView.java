package com.pregunta.especial.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

/**
 * Renamed to BokehBackground internally to keep the redesign logic while 
 * avoiding build issues if file pointers exist.
 */
public class PaperTextureView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private LinearGradient gradient;

    public PaperTextureView(Context context) {
        super(context);
        setWillNotDraw(false);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            gradient = new LinearGradient(0, 0, w, h,
                    new int[]{Color.rgb(255, 245, 240), Color.rgb(240, 250, 255), Color.rgb(255, 235, 245)},
                    null, Shader.TileMode.CLAMP);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        // Soft Dreamy Gradient (Premium Bokeh Style)
        if (gradient != null) {
            paint.setShader(gradient);
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);
        }

        // Add soft blurred circles for bokeh effect
        paint.setStyle(Paint.Style.FILL);
        
        paint.setColor(Color.WHITE);
        paint.setAlpha(40);
        canvas.drawCircle(w * 0.2f, h * 0.3f, dp(120), paint);
        
        paint.setColor(Color.rgb(255, 220, 230));
        paint.setAlpha(30);
        canvas.drawCircle(w * 0.8f, h * 0.6f, dp(150), paint);

        paint.setColor(Color.rgb(220, 240, 255));
        paint.setAlpha(25);
        canvas.drawCircle(w * 0.4f, h * 0.8f, dp(100), paint);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
