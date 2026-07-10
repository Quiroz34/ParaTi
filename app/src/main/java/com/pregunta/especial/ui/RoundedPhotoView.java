package com.pregunta.especial.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.widget.ImageView;

public class RoundedPhotoView extends ImageView {
    private final Path clipPath = new Path();
    private final RectF rect = new RectF();
    private float radius;

    public RoundedPhotoView(Context context) {
        super(context);
        init();
    }

    public RoundedPhotoView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        radius = getResources().getDisplayMetrics().density * 18f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        rect.set(0, 0, getWidth(), getHeight());
        clipPath.reset();
        clipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clipPath);
        super.onDraw(canvas);
        canvas.restore();
    }
}
