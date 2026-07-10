package com.pregunta.especial.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

public class DoodleMascotView extends View {
    public static final int CAT = 0;
    public static final int BIRD = 1;
    public static final int HEARTS = 2;
    public static final int DINO = 3;
    public static final int ENVELOPE = 4;
    public static final int FLOWERS = 5;
    public static final int LOCK = 6;
    public static final int STARS = 7;
    public static final int FROG = 8;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int type;
    private long startedAt;
    private static final int ANIMATION_PADDING_DP = 10;

    public DoodleMascotView(Context context, int type) {
        super(context);
        this.type = type;
        startedAt = System.currentTimeMillis();
        paint.setDither(true);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        setWillNotDraw(false);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        setMeasuredDimension(width, type == HEARTS ? dp(150) : dp(146));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float t = (System.currentTimeMillis() - startedAt) / 420f;
        float bob = (float) Math.sin(t) * dp(4);
        drawGroundShadow(canvas, t);
        canvas.save();
        canvas.translate(0, dp(ANIMATION_PADDING_DP) + bob);
        if (type == BIRD) {
            drawBird(canvas);
            drawMusicNotes(canvas, t);
        } else if (type == HEARTS) {
            drawHearts(canvas);
        } else if (type == DINO) {
            drawFrog(canvas);
        } else if (type == ENVELOPE) {
            drawEnvelope(canvas);
        } else if (type == FLOWERS) {
            drawFlowerPatch(canvas);
        } else if (type == LOCK) {
            drawLock(canvas);
        } else if (type == STARS) {
            drawStars(canvas);
        } else if (type == FROG) {
            drawFrog(canvas);
        } else {
            drawCat(canvas);
        }
        canvas.restore();
        if (getWindowToken() != null) postInvalidateDelayed(160);
    }

    private void drawGroundShadow(Canvas canvas, float t) {
        float cx = getWidth() / 2f;
        float width = dp(type == HEARTS ? 142 : 118) + (float) Math.sin(t) * dp(4);
        float y = dp(ANIMATION_PADDING_DP);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(34, 47, 38, 44));
        canvas.drawOval(new RectF(cx - width / 2f, y + dp(type == HEARTS ? 120 : 112), cx + width / 2f, y + dp(type == HEARTS ? 132 : 124)), paint);
    }

    private void drawCat(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = dp(62);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(98, 157, 105));
        canvas.drawOval(new RectF(cx - dp(52), cy + dp(12), cx + dp(52), cy + dp(62)), paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(4));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(Color.rgb(52, 92, 58));
        canvas.drawOval(new RectF(cx - dp(52), cy + dp(12), cx + dp(52), cy + dp(62)), paint);

        paint.setStrokeWidth(dp(3));
        canvas.drawArc(new RectF(cx + dp(34), cy - dp(6), cx + dp(86), cy + dp(52)), -58, 230, false, paint);
        canvas.drawArc(new RectF(cx + dp(44), cy + dp(4), cx + dp(72), cy + dp(36)), -62, 210, false, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(238, 238, 234));
        Path head = new Path();
        head.moveTo(cx - dp(44), cy - dp(28));
        head.lineTo(cx - dp(28), cy - dp(54));
        head.lineTo(cx - dp(10), cy - dp(32));
        head.quadTo(cx, cy - dp(38), cx + dp(10), cy - dp(32));
        head.lineTo(cx + dp(28), cy - dp(54));
        head.lineTo(cx + dp(44), cy - dp(28));
        head.quadTo(cx + dp(50), cy + dp(16), cx, cy + dp(22));
        head.quadTo(cx - dp(50), cy + dp(16), cx - dp(44), cy - dp(28));
        canvas.drawPath(head, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(4));
        paint.setColor(Color.rgb(93, 93, 90));
        canvas.drawPath(head, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(255, 178, 190));
        canvas.drawOval(new RectF(cx - dp(33), cy - dp(39), cx - dp(22), cy - dp(27)), paint);
        canvas.drawOval(new RectF(cx + dp(22), cy - dp(39), cx + dp(33), cy - dp(27)), paint);
        paint.setAlpha(120);
        canvas.drawCircle(cx - dp(25), cy, dp(8), paint);
        canvas.drawCircle(cx + dp(25), cy, dp(8), paint);
        paint.setAlpha(255);

        paint.setColor(Color.rgb(45, 40, 42));
        canvas.drawCircle(cx - dp(14), cy - dp(8), dp(4), paint);
        canvas.drawCircle(cx + dp(14), cy - dp(8), dp(4), paint);
        canvas.drawOval(new RectF(cx - dp(4), cy, cx + dp(4), cy + dp(5)), paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(3));
        canvas.drawLine(cx - dp(34), cy - dp(8), cx - dp(56), cy - dp(14), paint);
        canvas.drawLine(cx - dp(34), cy + dp(1), cx - dp(58), cy + dp(1), paint);
        canvas.drawLine(cx + dp(34), cy - dp(8), cx + dp(56), cy - dp(14), paint);
        canvas.drawLine(cx + dp(34), cy + dp(1), cx + dp(58), cy + dp(1), paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(238, 238, 234));
        canvas.drawOval(new RectF(cx - dp(36), cy + dp(30), cx - dp(15), cy + dp(61)), paint);
        canvas.drawOval(new RectF(cx + dp(15), cy + dp(30), cx + dp(36), cy + dp(61)), paint);
    }

    private void drawFrog(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = dp(58);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(149, 218, 111));
        canvas.drawOval(new RectF(cx - dp(58), cy - dp(28), cx + dp(58), cy + dp(48)), paint);

        paint.setColor(Color.argb(105, 255, 255, 236));
        canvas.drawOval(new RectF(cx - dp(35), cy - dp(16), cx + dp(35), cy + dp(35)), paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(4));
        paint.setColor(Color.rgb(43, 42, 39));
        canvas.drawOval(new RectF(cx - dp(58), cy - dp(28), cx + dp(58), cy + dp(48)), paint);
        drawSketchOval(canvas, new RectF(cx - dp(56), cy - dp(26), cx + dp(56), cy + dp(47)), dp(2), Color.argb(70, 43, 42, 39));

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(149, 218, 111));
        canvas.drawCircle(cx - dp(32), cy - dp(34), dp(22), paint);
        canvas.drawCircle(cx + dp(32), cy - dp(34), dp(22), paint);
        paint.setColor(Color.argb(90, 255, 255, 236));
        canvas.drawCircle(cx - dp(38), cy - dp(42), dp(7), paint);
        canvas.drawCircle(cx + dp(26), cy - dp(42), dp(7), paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(4));
        paint.setColor(Color.rgb(43, 42, 39));
        canvas.drawCircle(cx - dp(32), cy - dp(34), dp(22), paint);
        canvas.drawCircle(cx + dp(32), cy - dp(34), dp(22), paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(cx - dp(32), cy - dp(35), dp(11), paint);
        canvas.drawCircle(cx + dp(32), cy - dp(35), dp(11), paint);
        paint.setColor(Color.rgb(43, 42, 39));
        canvas.drawCircle(cx - dp(28), cy - dp(34), dp(5), paint);
        canvas.drawCircle(cx + dp(28), cy - dp(34), dp(5), paint);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(cx - dp(26), cy - dp(37), dp(2), paint);
        canvas.drawCircle(cx + dp(30), cy - dp(37), dp(2), paint);

        paint.setColor(Color.rgb(255, 151, 174));
        paint.setAlpha(145);
        canvas.drawCircle(cx - dp(39), cy + dp(6), dp(10), paint);
        canvas.drawCircle(cx + dp(39), cy + dp(6), dp(10), paint);
        paint.setAlpha(255);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(3));
        paint.setColor(Color.rgb(43, 42, 39));
        canvas.drawArc(new RectF(cx - dp(22), cy - dp(2), cx + dp(22), cy + dp(26)), 22, 136, false, paint);
        canvas.drawLine(cx - dp(12), cy - dp(4), cx - dp(16), cy - dp(8), paint);
        canvas.drawLine(cx + dp(12), cy - dp(4), cx + dp(16), cy - dp(8), paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(117, 186, 86));
        canvas.drawOval(new RectF(cx - dp(67), cy + dp(32), cx - dp(25), cy + dp(56)), paint);
        canvas.drawOval(new RectF(cx + dp(25), cy + dp(32), cx + dp(67), cy + dp(56)), paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(3));
        paint.setColor(Color.rgb(43, 42, 39));
        canvas.drawOval(new RectF(cx - dp(67), cy + dp(32), cx - dp(25), cy + dp(56)), paint);
        canvas.drawOval(new RectF(cx + dp(25), cy + dp(32), cx + dp(67), cy + dp(56)), paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        paint.setColor(Color.argb(80, 55, 108, 49));
        canvas.drawLine(cx - dp(38), cy + dp(18), cx - dp(12), cy + dp(11), paint);
        canvas.drawLine(cx + dp(15), cy + dp(14), cx + dp(42), cy + dp(20), paint);
        canvas.drawLine(cx - dp(52), cy + dp(44), cx - dp(35), cy + dp(40), paint);
        canvas.drawLine(cx + dp(35), cy + dp(40), cx + dp(52), cy + dp(44), paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(AppColors.ROSE);
        drawSingleHeart(canvas, cx, cy + dp(47), dp(9), AppColors.ROSE);
    }

    private void drawBird(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = dp(62);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(255, 219, 177));
        canvas.drawOval(new RectF(cx - dp(40), cy - dp(42), cx + dp(36), cy + dp(44)), paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(4));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(Color.rgb(58, 44, 42));
        canvas.drawOval(new RectF(cx - dp(40), cy - dp(42), cx + dp(36), cy + dp(44)), paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(222, 170, 119));
        Path beak = new Path();
        beak.moveTo(cx + dp(32), cy - dp(8));
        beak.lineTo(cx + dp(52), cy + dp(3));
        beak.lineTo(cx + dp(32), cy + dp(13));
        beak.close();
        canvas.drawPath(beak, paint);

        paint.setColor(Color.rgb(45, 40, 42));
        canvas.drawCircle(cx + dp(18), cy - dp(12), dp(4), paint);
        paint.setColor(Color.rgb(255, 159, 171));
        paint.setAlpha(120);
        canvas.drawCircle(cx + dp(4), cy + dp(1), dp(7), paint);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(3));
        canvas.drawArc(new RectF(cx - dp(18), cy - dp(30), cx + dp(5), cy - dp(4)), 35, 120, false, paint);
        canvas.drawArc(new RectF(cx - dp(24), cy + dp(5), cx + dp(5), cy + dp(32)), 210, 115, false, paint);
        canvas.drawLine(cx - dp(20), cy + dp(44), cx - dp(26), cy + dp(52), paint);
        canvas.drawLine(cx + dp(10), cy + dp(44), cx + dp(16), cy + dp(52), paint);
    }

    private void drawHearts(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = dp(62);
        drawSingleHeart(canvas, cx, cy, dp(28), AppColors.ROSE);
        drawSingleHeart(canvas, cx - dp(48), cy + dp(22), dp(16), AppColors.CORAL);
        drawSingleHeart(canvas, cx + dp(48), cy + dp(22), dp(16), AppColors.GOLD);
    }

    private void drawDino(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = dp(66);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(178, 229, 131));
        Path body = new Path();
        body.moveTo(cx - dp(30), cy - dp(24));
        body.quadTo(cx - dp(58), cy - dp(2), cx - dp(38), cy + dp(28));
        body.quadTo(cx - dp(4), cy + dp(56), cx + dp(38), cy + dp(30));
        body.quadTo(cx + dp(56), cy + dp(18), cx + dp(54), cy - dp(4));
        body.quadTo(cx + dp(26), cy - dp(34), cx - dp(30), cy - dp(24));
        canvas.drawPath(body, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(4));
        paint.setColor(Color.rgb(43, 42, 39));
        canvas.drawPath(body, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(178, 229, 131));
        Path neck = new Path();
        neck.moveTo(cx - dp(42), cy - dp(2));
        neck.quadTo(cx - dp(76), cy - dp(38), cx - dp(52), cy - dp(60));
        neck.quadTo(cx - dp(15), cy - dp(69), cx + dp(6), cy - dp(38));
        neck.quadTo(cx - dp(13), cy - dp(16), cx - dp(24), cy + dp(8));
        neck.close();
        canvas.drawPath(neck, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(4));
        paint.setColor(Color.rgb(43, 42, 39));
        canvas.drawPath(neck, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(43, 42, 39));
        canvas.drawCircle(cx - dp(28), cy - dp(48), dp(3), paint);
        paint.setColor(Color.rgb(255, 154, 169));
        paint.setAlpha(130);
        canvas.drawCircle(cx - dp(42), cy - dp(36), dp(7), paint);
        paint.setAlpha(255);
        paint.setColor(Color.rgb(43, 42, 39));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(3));
        canvas.drawArc(new RectF(cx - dp(18), cy - dp(42), cx + dp(2), cy - dp(24)), 40, 108, false, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(146, 203, 91));
        canvas.drawOval(new RectF(cx - dp(2), cy - dp(10), cx + dp(26), cy + dp(21)), paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(3));
        paint.setColor(Color.rgb(43, 42, 39));
        canvas.drawOval(new RectF(cx - dp(2), cy - dp(10), cx + dp(26), cy + dp(21)), paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(4));
        paint.setColor(Color.rgb(43, 42, 39));
        canvas.drawLine(cx - dp(4), cy + dp(38), cx - dp(8), cy + dp(56), paint);
        canvas.drawLine(cx + dp(24), cy + dp(36), cx + dp(35), cy + dp(53), paint);
        canvas.drawLine(cx + dp(45), cy + dp(15), cx + dp(74), cy + dp(29), paint);

        drawBouquet(canvas, cx - dp(68), cy - dp(48));
    }

    private void drawBouquet(Canvas canvas, float x, float y) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        paint.setColor(Color.rgb(43, 105, 59));
        for (int i = 0; i < 7; i++) {
            canvas.drawLine(x + dp(18), y + dp(42), x + dp(2 + i * 5), y + dp(12 + (i % 3) * 4), paint);
        }
        int[] flowerColors = {AppColors.ROSE, AppColors.CORAL, Color.rgb(248, 90, 112)};
        for (int i = 0; i < 7; i++) {
            float fx = x + dp(2 + i * 5);
            float fy = y + dp(8 + (i % 3) * 5);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(flowerColors[i % flowerColors.length]);
            canvas.drawCircle(fx - dp(3), fy, dp(4), paint);
            canvas.drawCircle(fx + dp(3), fy, dp(4), paint);
            canvas.drawCircle(fx, fy - dp(3), dp(4), paint);
            canvas.drawCircle(fx, fy + dp(3), dp(4), paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            paint.setColor(Color.rgb(43, 42, 39));
            canvas.drawCircle(fx, fy, dp(6), paint);
        }
    }

    private void drawEnvelope(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = dp(64);
        RectF rect = new RectF(cx - dp(56), cy - dp(32), cx + dp(56), cy + dp(34));
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(255, 252, 246));
        canvas.drawRoundRect(rect, dp(12), dp(12), paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(4));
        paint.setColor(Color.rgb(43, 42, 39));
        canvas.drawRoundRect(rect, dp(12), dp(12), paint);
        canvas.drawLine(rect.left + dp(5), rect.top + dp(6), cx, cy + dp(8), paint);
        canvas.drawLine(rect.right - dp(5), rect.top + dp(6), cx, cy + dp(8), paint);
        canvas.drawLine(rect.left + dp(8), rect.bottom - dp(6), cx - dp(8), cy + dp(2), paint);
        canvas.drawLine(rect.right - dp(8), rect.bottom - dp(6), cx + dp(8), cy + dp(2), paint);
        drawSingleHeart(canvas, cx, cy - dp(4), dp(12), AppColors.ROSE);
    }

    private void drawFlowerPatch(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = dp(72);
        for (int i = 0; i < 7; i++) {
            float x = cx - dp(60) + i * dp(20);
            float y = cy + (i % 2 == 0 ? dp(8) : -dp(8));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(3));
            paint.setColor(Color.rgb(72, 129, 58));
            canvas.drawLine(x, y + dp(28), x, y + dp(4), paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(i % 3 == 0 ? AppColors.ROSE : (i % 3 == 1 ? AppColors.GOLD : AppColors.CORAL));
            canvas.drawCircle(x - dp(5), y, dp(6), paint);
            canvas.drawCircle(x + dp(5), y, dp(6), paint);
            canvas.drawCircle(x, y - dp(5), dp(6), paint);
            canvas.drawCircle(x, y + dp(5), dp(6), paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            paint.setColor(Color.rgb(43, 42, 39));
            canvas.drawCircle(x, y, dp(10), paint);
        }
    }

    private void drawLock(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = dp(70);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(5));
        paint.setColor(Color.rgb(43, 42, 39));
        canvas.drawArc(new RectF(cx - dp(34), cy - dp(58), cx + dp(34), cy + dp(12)), 200, 140, false, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(255, 211, 116));
        RectF body = new RectF(cx - dp(48), cy - dp(16), cx + dp(48), cy + dp(48));
        canvas.drawRoundRect(body, dp(14), dp(14), paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(4));
        canvas.drawRoundRect(body, dp(14), dp(14), paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(43, 42, 39));
        canvas.drawCircle(cx, cy + dp(10), dp(6), paint);
        canvas.drawRect(cx - dp(3), cy + dp(12), cx + dp(3), cy + dp(30), paint);
    }

    private void drawStars(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = dp(62);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(38, 57, 89));
        canvas.drawOval(new RectF(cx - dp(70), cy - dp(42), cx + dp(70), cy + dp(48)), paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(4));
        paint.setColor(Color.rgb(43, 42, 39));
        canvas.drawOval(new RectF(cx - dp(70), cy - dp(42), cx + dp(70), cy + dp(48)), paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(AppColors.GOLD);
        for (int i = 0; i < 8; i++) {
            float x = cx - dp(48) + i * dp(14);
            float y = cy - dp(18) + (i % 3) * dp(16);
            drawSpark(canvas, x, y, dp(7));
        }
    }

    private void drawMusicNotes(Canvas canvas, float t) {
        float cx = getWidth() / 2f;
        float y = dp(28) + (float) Math.sin(t * 1.4f) * dp(4);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(3));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(AppColors.ROSE);
        canvas.drawLine(cx - dp(64), y, cx - dp(64), y + dp(20), paint);
        canvas.drawLine(cx - dp(64), y, cx - dp(48), y + dp(4), paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawOval(new RectF(cx - dp(74), y + dp(17), cx - dp(62), y + dp(28)), paint);
        paint.setColor(AppColors.TEAL);
        canvas.drawLine(cx + dp(50), y + dp(2), cx + dp(50), y + dp(23), paint);
        canvas.drawLine(cx + dp(50), y + dp(2), cx + dp(66), y + dp(7), paint);
        canvas.drawOval(new RectF(cx + dp(40), y + dp(20), cx + dp(52), y + dp(31)), paint);
    }

    private void drawSpark(Canvas canvas, float x, float y, float r) {
        Path star = new Path();
        star.moveTo(x, y - r);
        star.lineTo(x + r * 0.35f, y - r * 0.35f);
        star.lineTo(x + r, y);
        star.lineTo(x + r * 0.35f, y + r * 0.35f);
        star.lineTo(x, y + r);
        star.lineTo(x - r * 0.35f, y + r * 0.35f);
        star.lineTo(x - r, y);
        star.lineTo(x - r * 0.35f, y - r * 0.35f);
        star.close();
        canvas.drawPath(star, paint);
    }

    private void drawSingleHeart(Canvas canvas, float x, float y, float size, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        Path path = new Path();
        path.moveTo(x, y + size * 1.25f);
        path.cubicTo(x - size * 1.75f, y + size * 0.35f, x - size * 1.30f, y - size, x - size * 0.48f, y - size);
        path.cubicTo(x - size * 0.14f, y - size, x, y - size * 0.78f, x, y - size * 0.52f);
        path.cubicTo(x, y - size * 0.78f, x + size * 0.14f, y - size, x + size * 0.48f, y - size);
        path.cubicTo(x + size * 1.30f, y - size, x + size * 1.75f, y + size * 0.35f, x, y + size * 1.25f);
        path.close();
        canvas.drawPath(path, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(4));
        paint.setColor(Color.rgb(65, 55, 58));
        canvas.drawPath(path, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(Math.max(1f, size * 0.11f));
        paint.setColor(Color.argb(95, 255, 255, 255));
        Path shine = new Path();
        shine.moveTo(x - size * 0.62f, y - size * 0.22f);
        shine.cubicTo(x - size * 0.38f, y - size * 0.55f, x - size * 0.04f, y - size * 0.28f, x - size * 0.12f, y + size * 0.18f);
        canvas.drawPath(shine, paint);

        paint.setStrokeWidth(Math.max(1f, size * 0.06f));
        paint.setColor(Color.argb(48, 75, 45, 58));
        canvas.drawLine(x - size * 0.62f, y + size * 0.42f, x - size * 0.18f, y + size * 0.74f, paint);
        canvas.drawLine(x + size * 0.18f, y + size * 0.58f, x + size * 0.55f, y + size * 0.28f, paint);
        paint.setAlpha(255);
    }

    private void drawSketchOval(Canvas canvas, RectF oval, float width, int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(width);
        paint.setColor(color);
        canvas.drawOval(oval, paint);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
