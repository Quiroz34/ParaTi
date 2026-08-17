package com.pregunta.especial.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import java.util.Random;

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
    private final Random random = new Random();
    private static final int ANIMATION_PADDING_DP = 15;

    private float jumpOffset = 0f;
    private ValueAnimator jumpAnimator;
    private float lookX = 0f, lookY = 0f; 
    private boolean hasGift;
    private int accessoryType = -1; // 0: Straw hat, 1: Flower crown, 2: Scarf

    private final RectF rectF = new RectF();
    private final Path path = new Path();
    private RadialGradient bodyGrad;
    private RadialGradient birdGrad;

    public DoodleMascotView(Context context, int type) {
        super(context);
        this.type = type;
        startedAt = System.currentTimeMillis();
        paint.setDither(true);
        setWillNotDraw(false);
        hasGift = random.nextBoolean() && (type == FROG);
        
        if (type == FROG) {
            int month = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH);
            if (month == java.util.Calendar.DECEMBER || month == java.util.Calendar.JANUARY) accessoryType = 2;
            else if (random.nextFloat() > 0.7f) accessoryType = random.nextInt(2); 
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), dp(175));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            float cx = w / 2f;
            float cy = dp(65);
            bodyGrad = new RadialGradient(cx, cy, dp(75), new int[]{Color.rgb(160, 245, 120), Color.rgb(80, 170, 70)}, null, Shader.TileMode.CLAMP);
            birdGrad = new RadialGradient(cx, cy, dp(60), new int[]{Color.rgb(255, 235, 160), Color.rgb(240, 185, 90)}, null, Shader.TileMode.CLAMP);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            triggerJump();
            performClick();
            return true;
        }
        float nx = (event.getX() / getWidth()) * 2f - 1f;
        float ny = (event.getY() / getHeight()) * 2f - 1f;
        lookX = Math.max(-1f, Math.min(1f, nx));
        lookY = Math.max(-1f, Math.min(1f, ny));
        invalidate();
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private void triggerJump() {
        if (jumpAnimator != null && jumpAnimator.isRunning()) return;
        jumpAnimator = ValueAnimator.ofFloat(0f, -dp(45), 0f);
        jumpAnimator.setDuration(700);
        jumpAnimator.setInterpolator(new OvershootInterpolator());
        jumpAnimator.addUpdateListener(a -> {
            jumpOffset = (float) a.getAnimatedValue();
            invalidate();
        });
        jumpAnimator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        
        float t = (System.currentTimeMillis() - startedAt) / 1000f;
        float bob = (float) Math.sin(t * 2.2f) * dp(4);
        
        canvas.save();
        canvas.translate(0, dp(ANIMATION_PADDING_DP) + bob + jumpOffset);
        
        switch (type) {
            case FROG:
            case DINO:
                drawRealisticFrog(canvas, t);
                break;
            case BIRD:
                drawRealisticBird(canvas, t);
                break;
            case HEARTS:
                drawRealisticHearts(canvas, t);
                break;
            case LOCK:
                drawRealisticLock(canvas);
                break;
            case STARS:
                drawRealisticStars(canvas, t);
                break;
            case FLOWERS:
                drawRealisticFlowers(canvas);
                break;
            case ENVELOPE:
                drawRealisticEnvelope(canvas);
                break;
            default:
                drawRealisticFrog(canvas, t);
                break;
        }
        
        canvas.restore();
        postInvalidateDelayed(32);
    }

    private void drawRealisticFrog(Canvas canvas, float t) {
        float cx = getWidth() / 2f;
        float cy = dp(65);
        
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(45, 120, 210, 255));
        float ripple = (float)Math.sin(t * 3.5f) * dp(12);
        rectF.set(cx - dp(75) - ripple, cy + dp(48), cx + dp(75) + ripple, cy + dp(68));
        canvas.drawOval(rectF, paint);
        
        paint.setColor(Color.rgb(50, 140, 90));
        rectF.set(cx - dp(68), cy + dp(42), cx + dp(68), cy + dp(62));
        canvas.drawOval(rectF, paint);
        
        paint.setColor(Color.rgb(90, 180, 80));
        rectF.set(cx - dp(68), cy + dp(22), cx - dp(35), cy + dp(55));
        canvas.drawOval(rectF, paint);
        rectF.set(cx + dp(35), cy + dp(22), cx + dp(68), cy + dp(58));
        canvas.drawOval(rectF, paint);
        
        if (bodyGrad != null) {
            paint.setShader(bodyGrad);
            rectF.set(cx - dp(52), cy - dp(22), cx + dp(52), cy + dp(52));
            canvas.drawOval(rectF, paint);
            paint.setShader(null);
        }
        
        paint.setColor(Color.rgb(255, 255, 235)); paint.setAlpha(190);
        rectF.set(cx - dp(32), cy + dp(8), cx + dp(32), cy + dp(48));
        canvas.drawOval(rectF, paint);
        paint.setAlpha(255);
        
        boolean blinking = (t * 14) % 70 < 2.5f;
        drawInteractiveEye(canvas, cx - dp(28), cy - dp(28), dp(30), blinking);
        drawInteractiveEye(canvas, cx + dp(28), cy - dp(28), dp(30), blinking);
        
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(4)); paint.setStrokeCap(Paint.Cap.ROUND); paint.setColor(Color.rgb(60, 110, 50));
        rectF.set(cx - dp(16), cy + dp(12), cx + dp(16), cy + dp(28));
        canvas.drawArc(rectF, 20, 140, false, paint);
        
        if (hasGift) drawMouthFlower(canvas, cx + dp(10), cy + dp(18));
        paint.setStyle(Paint.Style.FILL); paint.setColor(Color.rgb(105, 195, 90));
        canvas.drawCircle(cx - dp(22), cy + dp(44), dp(8), paint); canvas.drawCircle(cx + dp(22), cy + dp(44), dp(8), paint);
        
        if (accessoryType == 0) drawStrawHat(canvas, cx, cy - dp(52));
        else if (accessoryType == 1) drawFlowerCrown(canvas, cx, cy - dp(48));
        else if (accessoryType == 2) drawScarf(canvas, cx, cy + dp(10));
        drawRealisticHeart(canvas, cx, cy + dp(52), dp(10), AppColors.ROSE);
    }

    private void drawInteractiveEye(Canvas canvas, float x, float y, float size, boolean closed) {
        paint.setStyle(Paint.Style.FILL); paint.setColor(Color.rgb(90, 180, 80)); canvas.drawCircle(x, y, size * 0.55f, paint);
        if (closed) {
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(4.5f)); paint.setColor(Color.rgb(55, 110, 45));
            rectF.set(x - size*0.4f, y - dp(2.5f), x + size*0.4f, y + dp(2.5f));
            canvas.drawArc(rectF, 0, 180, false, paint); return;
        }
        paint.setColor(Color.WHITE); canvas.drawCircle(x, y, size * 0.48f, paint);
        float px = x + lookX * dp(5); float py = y + lookY * dp(4); paint.setColor(AppColors.INK);
        rectF.set(px - size*0.35f, py - size*0.25f, px + size*0.35f, py + size*0.25f);
        canvas.drawOval(rectF, paint);
        paint.setColor(Color.WHITE); canvas.drawCircle(px - size*0.16f, py - size*0.12f, size * 0.14f, paint);
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(1)); paint.setColor(Color.rgb(60, 55, 70)); paint.setAlpha(100);
        canvas.drawCircle(x, y, size * 0.55f, paint);
    }

    private void drawMouthFlower(Canvas canvas, float x, float y) {
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(2.5f)); paint.setColor(Color.rgb(100, 150, 80));
        canvas.drawLine(x, y, x + dp(18), y - dp(12), paint);
        paint.setStyle(Paint.Style.FILL); paint.setColor(AppColors.ROSE); canvas.drawCircle(x + dp(18), y - dp(18), dp(7), paint);
        paint.setColor(AppColors.GOLD); canvas.drawCircle(x + dp(18), y - dp(18), dp(3), paint);
    }

    private void drawStrawHat(Canvas canvas, float cx, float cy) {
        paint.setStyle(Paint.Style.FILL); paint.setColor(Color.rgb(230, 200, 130));
        rectF.set(cx - dp(45), cy - dp(5), cx + dp(45), cy + dp(10));
        canvas.drawOval(rectF, paint);
        rectF.set(cx - dp(22), cy - dp(18), cx + dp(22), cy + dp(2));
        canvas.drawRoundRect(rectF, dp(8), dp(8), paint);
        paint.setColor(AppColors.ROSE); canvas.drawRect(cx - dp(22), cy - dp(3), cx + dp(22), cy + dp(1), paint);
    }

    private void drawFlowerCrown(Canvas canvas, float cx, float cy) {
        paint.setStyle(Paint.Style.FILL);
        for(int i=0; i<6; i++) {
            float fx = cx - dp(30) + i*dp(12); float fy = cy + (float)Math.sin(i)*dp(5);
            paint.setColor(i%2==0 ? AppColors.CORAL : AppColors.GOLD); canvas.drawCircle(fx, fy, dp(7), paint);
        }
    }

    private void drawScarf(Canvas canvas, float cx, float cy) {
        paint.setStyle(Paint.Style.FILL); paint.setColor(AppColors.ROSE);
        rectF.set(cx - dp(35), cy, cx + dp(35), cy + dp(12));
        canvas.drawRoundRect(rectF, dp(6), dp(6), paint);
        rectF.set(cx + dp(15), cy + dp(5), cx + dp(28), cy + dp(35));
        canvas.drawRoundRect(rectF, dp(4), dp(4), paint);
    }

    private void drawRealisticBird(Canvas canvas, float t) {
        float cx = getWidth() / 2f; float cy = dp(65);
        if (birdGrad != null) {
            paint.setShader(birdGrad);
            rectF.set(cx - dp(48), cy - dp(48), cx + dp(42), cy + dp(42));
            canvas.drawOval(rectF, paint);
            paint.setShader(null);
        }
        drawInteractiveEye(canvas, cx + dp(20), cy - dp(14), dp(22), false);
        paint.setColor(Color.rgb(255, 130, 50));
        path.reset(); path.moveTo(cx+dp(38), cy-dp(10)); path.lineTo(cx+dp(55), cy+dp(2)); path.lineTo(cx+dp(38), cy+dp(14)); path.close();
        canvas.drawPath(path, paint);
    }

    private void drawRealisticHearts(Canvas canvas, float t) {
        float cx = getWidth() / 2f; float cy = dp(70);
        drawRealisticHeart(canvas, cx, cy, dp(42), AppColors.ROSE); drawRealisticHeart(canvas, cx - dp(60), cy + dp(32), dp(24), AppColors.CORAL); drawRealisticHeart(canvas, cx + dp(60), cy + dp(32), dp(24), AppColors.GOLD);
    }

    private void drawRealisticHeart(Canvas canvas, float x, float y, float size, int color) {
        path.reset(); pPathHeart(path, x, y, size);
        paint.setStyle(Paint.Style.FILL); paint.setColor(color); canvas.drawPath(path, paint);
        paint.setColor(Color.WHITE); paint.setAlpha(90); canvas.drawCircle(x - size * 0.45f, y - size * 0.45f, size * 0.35f, paint); paint.setAlpha(255);
    }

    private void pPathHeart(Path p, float x, float y, float size) {
        p.moveTo(x, y + size * 1.3f); p.cubicTo(x - size * 1.8f, y + size * 0.4f, x - size * 1.4f, y - size, x - size * 0.5f, y - size); p.cubicTo(x - size * 0.15f, y - size, x, y - size * 0.8f, x, y - size * 0.5f); p.cubicTo(x, y - size * 0.8f, x + size * 0.15f, y - size, x + size * 0.5f, y - size); p.cubicTo(x + size * 1.4f, y - size, x + size * 1.8f, y + size * 0.4f, x, y + size * 1.3f); p.close();
    }

    private void drawRealisticLock(Canvas canvas) {
        float cx = getWidth() / 2f; float cy = dp(70);
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(6)); paint.setColor(Color.rgb(100, 100, 100));
        rectF.set(cx - dp(30), cy - dp(50), cx + dp(30), cy + dp(10));
        canvas.drawArc(rectF, 200, 140, false, paint);
        paint.setStyle(Paint.Style.FILL); paint.setColor(AppColors.GOLD);
        rectF.set(cx - dp(40), cy - dp(10), cx + dp(40), cy + dp(45));
        canvas.drawRoundRect(rectF, dp(12), dp(12), paint);
        paint.setColor(AppColors.INK); canvas.drawCircle(cx, cy + dp(10), dp(5), paint); canvas.drawRect(cx - dp(2), cy + dp(12), cx + dp(2), cy + dp(28), paint);
    }

    private void drawRealisticStars(Canvas canvas, float t) {
        float cx = getWidth() / 2f; float cy = dp(65);
        paint.setStyle(Paint.Style.FILL); paint.setColor(Color.rgb(40, 50, 90));
        rectF.set(cx - dp(65), cy - dp(40), cx + dp(65), cy + dp(45));
        canvas.drawOval(rectF, paint);
        for (int i = 0; i < 6; i++) {
            float sx = cx - dp(40) + i * dp(16); float sy = cy - dp(20) + (i % 2) * dp(25);
            paint.setColor(AppColors.GOLD); paint.setAlpha(150 + (int)(Math.sin(t * 3 + i) * 105)); canvas.drawCircle(sx, sy, dp(5), paint);
        }
    }

    private void drawRealisticFlowers(Canvas canvas) {
        float cx = getWidth() / 2f; float cy = dp(75);
        for (int i = 0; i < 5; i++) {
            float x = cx - dp(40) + i * dp(20); float y = cy + (i % 2 == 0 ? dp(5) : -dp(5));
            paint.setStyle(Paint.Style.FILL); paint.setColor(Color.rgb(80, 140, 70)); canvas.drawRect(x - dp(2), y, x + dp(2), y + dp(20), paint);
            paint.setColor(i % 2 == 0 ? AppColors.ROSE : AppColors.GOLD); canvas.drawCircle(x, y - dp(5), dp(10), paint);
        }
    }

    private void drawRealisticEnvelope(Canvas canvas) {
        float cx = getWidth() / 2f; float cy = dp(64);
        rectF.set(cx - dp(56), cy - dp(32), cx + dp(56), cy + dp(34));
        paint.setStyle(Paint.Style.FILL); paint.setColor(Color.WHITE); canvas.drawRoundRect(rectF, dp(10), dp(10), paint);
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(2)); paint.setColor(Color.LTGRAY); canvas.drawRoundRect(rectF, dp(10), dp(10), paint);
        drawRealisticHeart(canvas, cx, cy - dp(5), dp(12), AppColors.ROSE);
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private float dp(float value) { return value * getResources().getDisplayMetrics().density; }
}
