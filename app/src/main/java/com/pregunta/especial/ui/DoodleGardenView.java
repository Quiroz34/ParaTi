package com.pregunta.especial.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

import java.util.Calendar;

public class DoodleGardenView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int growthDays = 0;
    private boolean night;
    private boolean dry;
    private int season;
    private float wateringProgress;
    private ValueAnimator wateringAnimator;

    public DoodleGardenView(Context context) {
        super(context);
        paint.setDither(true);
        season = currentSeason();
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        setWillNotDraw(false);
    }

    public void setFlowers(int flowers) {
        this.growthDays = Math.max(0, Math.min(flowers * 4, 56));
        invalidate();
    }

    public void setGrowthDays(int growthDays) {
        this.growthDays = Math.max(0, Math.min(growthDays, 56));
        invalidate();
    }

    public void setNight(boolean night) {
        this.night = night;
        invalidate();
    }

    public void setDry(boolean dry) {
        this.dry = dry;
        invalidate();
    }

    public void water() {
        if (wateringAnimator != null) wateringAnimator.cancel();
        wateringAnimator = ValueAnimator.ofFloat(0f, 1f);
        wateringAnimator.setDuration(1150);
        wateringAnimator.addUpdateListener(animation -> {
            wateringProgress = (float) animation.getAnimatedValue();
            invalidate();
        });
        wateringAnimator.start();
        postDelayed(() -> {
            wateringProgress = 0f;
            invalidate();
        }, 1400);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), dp(148));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float baseY = dp(112);

        drawSky(canvas);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(dry ? Color.rgb(214, 177, 122) : seasonGroundColor());
        Path ground = new Path();
        ground.moveTo(dp(10), baseY + dp(2));
        ground.cubicTo(getWidth() * 0.24f, baseY - dp(14), getWidth() * 0.58f, baseY + dp(18), getWidth() - dp(10), baseY - dp(5));
        ground.lineTo(getWidth() - dp(10), dp(132));
        ground.lineTo(dp(10), dp(132));
        ground.close();
        canvas.drawPath(ground, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(dry ? Color.argb(80, 126, 87, 48) : seasonGroundLineColor());
        for (int i = 0; i < 7; i++) {
            float y = baseY + dp(8 + i * 3);
            canvas.drawLine(dp(26 + i * 7), y, getWidth() - dp(42 + i * 5), y + dp((i % 2) - 1), paint);
        }

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(dp(3));
        paint.setColor(dry ? Color.rgb(143, 109, 72) : Color.rgb(81, 136, 61));
        canvas.drawLine(dp(28), baseY, getWidth() - dp(28), baseY, paint);

        int[] colors = seasonFlowerColors();
        int completeFlowers = Math.min(growthDays / 4, 11);
        int activeStage = growthDays % 4;
        int totalPlants = Math.min(12, completeFlowers + 1);
        float gap = totalPlants <= 1 ? 0 : (getWidth() - dp(88)) / (float) (totalPlants - 1);
        for (int i = 0; i < totalPlants; i++) {
            float x = totalPlants <= 1 ? getWidth() / 2f : dp(44) + gap * i;
            float y = baseY - dp(18 + (i % 3) * 8);
            int stage = i < completeFlowers ? 4 : (i == completeFlowers ? activeStage : 0);
            drawPlant(canvas, x, y, colors[i % colors.length], stage, i);
        }
        drawBees(canvas, completeFlowers);
        drawWateringCan(canvas);
        drawDroplets(canvas);
        if (!night && !dry && completeFlowers >= 3 && getWindowToken() != null) postInvalidateDelayed(170);
    }

    private void drawPlant(Canvas canvas, float x, float y, int color, int stage, int plantIndex) {
        if (stage == 0) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(dry ? Color.rgb(118, 85, 55) : Color.rgb(129, 89, 55));
            canvas.drawOval(new RectF(x - dp(7), y + dp(24), x + dp(7), y + dp(32)), paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            paint.setColor(AppColors.INK);
            canvas.drawArc(new RectF(x - dp(12), y + dp(16), x + dp(12), y + dp(34)), 20, 140, false, paint);
            return;
        }

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(3));
        paint.setColor(dry ? Color.rgb(130, 96, 59) : Color.rgb(81, 136, 61));
        int stemTop = stage == 1 ? 23 : (stage == 2 ? 13 : 7);
        Path stem = new Path();
        stem.moveTo(x, y + dp(30));
        stem.cubicTo(x - dp(2), y + dp(23), x + dp(3), y + dp(16), x, y + dp(stemTop));
        canvas.drawPath(stem, paint);

        if (stage >= 2) drawLeaves(canvas, x, y + dp(18));

        if (stage == 1) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(dry ? Color.rgb(155, 115, 70) : Color.rgb(97, 169, 90));
            drawPetal(canvas, x, y + dp(21), dp(6), dp(9), -12, paint.getColor());
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            paint.setColor(AppColors.INK);
            drawPetal(canvas, x, y + dp(21), dp(6), dp(9), -12, paint.getColor());
            return;
        }

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(dry ? Color.rgb(183, 132, 90) : color);
        if (stage == 2) {
            drawPetal(canvas, x, y + dp(6), dp(8), dp(13), 0, paint.getColor());
        } else if (dry) {
            drawPetal(canvas, x - dp(6), y + dp(7), dp(5), dp(11), -24, paint.getColor());
            drawPetal(canvas, x + dp(6), y + dp(7), dp(5), dp(11), 24, paint.getColor());
            drawPetal(canvas, x, y + dp(2), dp(5), dp(11), 0, paint.getColor());
        } else if (night || season == 3) {
            drawPetal(canvas, x - dp(5), y + dp(6), dp(5), dp(14), -22, paint.getColor());
            drawPetal(canvas, x + dp(5), y + dp(6), dp(5), dp(14), 22, paint.getColor());
            drawPetal(canvas, x, y - dp(3), dp(5), dp(14), 0, paint.getColor());
        } else if (season == 1) {
            for (int i = 0; i < 7; i++) {
                float a = i * 51.4f;
                double radians = Math.toRadians(a);
                drawPetal(canvas, x + (float) Math.cos(radians) * dp(7), y + (float) Math.sin(radians) * dp(7), dp(4), dp(10), a + 90f, paint.getColor());
            }
        } else if (season == 2) {
            for (int i = 0; i < 5; i++) {
                float a = i * 72f + 18f;
                double radians = Math.toRadians(a);
                drawPetal(canvas, x + (float) Math.cos(radians) * dp(6), y + (float) Math.sin(radians) * dp(6), dp(5), dp(12), a + 90f, paint.getColor());
            }
        } else if (plantIndex % 2 == 0) {
            for (int i = 0; i < 8; i++) {
                float a = i * 45f;
                double radians = Math.toRadians(a);
                drawPetal(canvas, x + (float) Math.cos(radians) * dp(7), y + (float) Math.sin(radians) * dp(7), dp(4), dp(8), a + 90f, paint.getColor());
            }
        } else {
            for (int i = 0; i < 6; i++) {
                float a = i * 60f;
                double radians = Math.toRadians(a);
                drawPetal(canvas, x + (float) Math.cos(radians) * dp(6), y + (float) Math.sin(radians) * dp(6), dp(5), dp(9), a + 90f, paint.getColor());
            }
        }

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        paint.setColor(AppColors.INK);
        if (stage == 2 || dry || night) {
            canvas.drawOval(new RectF(x - dp(12), y - dp(11), x + dp(12), y + dp(16)), paint);
        } else {
            canvas.drawCircle(x, y, dp(11), paint);
        }

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(dry ? Color.rgb(116, 82, 48) : Color.rgb(255, 236, 132));
        canvas.drawCircle(x, y, dp(4), paint);
        paint.setColor(Color.argb(85, 255, 255, 255));
        canvas.drawCircle(x - dp(1), y - dp(1), dp(2), paint);
    }

    private void drawSky(Canvas canvas) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(night ? Color.rgb(37, 50, 72) : seasonSkyColor());
        canvas.drawRoundRect(new RectF(dp(6), dp(4), getWidth() - dp(6), dp(132)), dp(20), dp(20), paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        paint.setColor(night ? Color.argb(44, 255, 236, 170) : Color.argb(52, 97, 161, 153));
        canvas.drawRoundRect(new RectF(dp(8), dp(6), getWidth() - dp(8), dp(130)), dp(18), dp(18), paint);

        paint.setColor(night ? AppColors.GOLD : Color.rgb(255, 218, 122));
        if (night) {
            canvas.drawCircle(getWidth() - dp(48), dp(34), dp(13), paint);
            paint.setColor(Color.rgb(37, 50, 72));
            canvas.drawCircle(getWidth() - dp(42), dp(30), dp(12), paint);
            paint.setColor(Color.rgb(255, 236, 132));
            for (int i = 0; i < 7; i++) {
                float x = dp(144 + i * 23);
                float y = dp(22 + (i % 3) * 17);
                drawSpark(canvas, x, y, dp(4));
            }
        } else {
            canvas.drawCircle(getWidth() - dp(48), dp(34), dp(15), paint);
            paint.setColor(Color.argb(180, 255, 255, 255));
            canvas.drawOval(new RectF(dp(152), dp(26), dp(224), dp(48)), paint);
            canvas.drawCircle(dp(174), dp(26), dp(15), paint);
            canvas.drawCircle(dp(203), dp(24), dp(13), paint);
            drawSeasonDetails(canvas);
        }
    }

    private void drawLeaves(Canvas canvas, float x, float y) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(dry ? Color.rgb(155, 115, 70) : Color.rgb(97, 169, 90));
        if (night) {
            drawLeaf(canvas, x + dp(2), y - dp(5), 1);
            drawLeaf(canvas, x - dp(2), y + dp(5), -1);
        } else {
            drawLeaf(canvas, x - dp(12), y - dp(1), -1);
            drawLeaf(canvas, x + dp(12), y - dp(1), 1);
        }
    }

    private void drawWateringCan(Canvas canvas) {
        float x = dp(24);
        float y = dp(16);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(113, 194, 205));
        RectF body = new RectF(x + dp(8), y + dp(24), x + dp(78), y + dp(67));
        canvas.drawRoundRect(body, dp(14), dp(14), paint);
        paint.setColor(Color.argb(72, 255, 255, 255));
        canvas.drawRoundRect(new RectF(x + dp(18), y + dp(30), x + dp(66), y + dp(49)), dp(10), dp(10), paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(3));
        paint.setColor(AppColors.INK);
        canvas.drawRoundRect(body, dp(12), dp(12), paint);
        canvas.drawRoundRect(new RectF(x + dp(26), y + dp(13), x + dp(58), y + dp(30)), dp(9), dp(9), paint);
        canvas.drawArc(new RectF(x - dp(8), y + dp(25), x + dp(26), y + dp(66)), 88, 195, false, paint);

        Path spout = new Path();
        spout.moveTo(x + dp(75), y + dp(35));
        spout.lineTo(x + dp(116), y + dp(18));
        spout.lineTo(x + dp(122), y + dp(31));
        spout.lineTo(x + dp(80), y + dp(48));
        spout.close();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(113, 194, 205));
        canvas.drawPath(spout, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(3));
        paint.setColor(AppColors.INK);
        canvas.drawPath(spout, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(AppColors.ROSE);
        canvas.drawCircle(x + dp(50), y + dp(46), dp(8), paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(255, 252, 246));
        Path shine = new Path();
        shine.moveTo(x + dp(24), y + dp(35));
        shine.lineTo(x + dp(47), y + dp(31));
        shine.lineTo(x + dp(38), y + dp(45));
        shine.close();
        canvas.drawPath(shine, paint);
    }

    private void drawDroplets(Canvas canvas) {
        if (wateringProgress <= 0f) return;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(92, 176, 230));
        float startX = dp(136);
        float startY = dp(38);
        for (int i = 0; i < 18; i++) {
            float offset = (wateringProgress * dp(98) + i * dp(13)) % dp(98);
            float x = startX + i * dp(10);
            float y = startY + offset;
            canvas.drawOval(new RectF(x - dp(3), y - dp(6), x + dp(3), y + dp(6)), paint);
            paint.setColor(Color.argb(120, 255, 255, 255));
            canvas.drawCircle(x - dp(1), y - dp(2), dp(1), paint);
            paint.setColor(Color.rgb(92, 176, 230));
        }
    }

    private void drawBees(Canvas canvas, int completeFlowers) {
        if (night || dry || completeFlowers < 3) return;
        int beeCount = Math.min(5, 1 + (completeFlowers - 3) / 2);
        float t = System.currentTimeMillis() / 520f;
        for (int i = 0; i < beeCount; i++) {
            float lane = i / (float) Math.max(1, beeCount - 1);
            float cx = dp(52) + lane * (getWidth() - dp(104));
            float x = cx + (float) Math.sin(t + i * 1.35f) * dp(14 + (i % 2) * 6);
            float y = dp(36 + (i % 3) * 17) + (float) Math.cos(t * 1.25f + i) * dp(7);
            drawBee(canvas, x, y, i % 2 == 0 ? 1 : -1);
        }
    }

    private void drawBee(Canvas canvas, float x, float y, int direction) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(150, 255, 255, 255));
        canvas.drawOval(new RectF(x - dp(8), y - dp(10), x + dp(1), y), paint);
        canvas.drawOval(new RectF(x - dp(1), y - dp(10), x + dp(8), y), paint);

        canvas.save();
        canvas.scale(direction, 1f, x, y);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(255, 211, 78));
        RectF body = new RectF(x - dp(8), y - dp(5), x + dp(8), y + dp(5));
        canvas.drawOval(body, paint);

        paint.setColor(Color.rgb(54, 45, 38));
        canvas.drawRect(x - dp(4), y - dp(5), x - dp(2), y + dp(5), paint);
        canvas.drawRect(x + dp(2), y - dp(5), x + dp(4), y + dp(5), paint);
        canvas.drawCircle(x + dp(7), y - dp(1), dp(3), paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(dp(1));
        canvas.drawLine(x - dp(8), y, x - dp(12), y - dp(4), paint);
        canvas.drawLine(x - dp(8), y, x - dp(12), y + dp(4), paint);
        canvas.restore();
    }

    private void drawPetal(Canvas canvas, float x, float y, float w, float h, float angle, int color) {
        canvas.save();
        canvas.rotate(angle, x, y);
        paint.setColor(color);
        Path petal = new Path();
        petal.moveTo(x, y - h);
        petal.cubicTo(x - w, y - h * 0.66f, x - w, y + h * 0.42f, x, y + h);
        petal.cubicTo(x + w, y + h * 0.42f, x + w, y - h * 0.66f, x, y - h);
        petal.close();
        canvas.drawPath(petal, paint);
        canvas.restore();
    }

    private void drawLeaf(Canvas canvas, float x, float y, int side) {
        Path leaf = new Path();
        leaf.moveTo(x, y);
        leaf.cubicTo(x + side * dp(9), y - dp(10), x + side * dp(22), y - dp(7), x + side * dp(24), y);
        leaf.cubicTo(x + side * dp(16), y + dp(8), x + side * dp(6), y + dp(8), x, y);
        leaf.close();
        canvas.drawPath(leaf, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1));
        paint.setColor(Color.argb(78, 30, 90, 45));
        canvas.drawLine(x + side * dp(3), y, x + side * dp(18), y - dp(1), paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(dry ? Color.rgb(155, 115, 70) : Color.rgb(97, 169, 90));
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

    private int currentSeason() {
        int month = Calendar.getInstance().get(Calendar.MONTH);
        if (month >= Calendar.MARCH && month <= Calendar.MAY) return 0;
        if (month >= Calendar.JUNE && month <= Calendar.AUGUST) return 1;
        if (month >= Calendar.SEPTEMBER && month <= Calendar.NOVEMBER) return 2;
        return 3;
    }

    private int seasonSkyColor() {
        if (season == 1) return Color.rgb(232, 250, 255);
        if (season == 2) return Color.rgb(255, 244, 226);
        if (season == 3) return Color.rgb(239, 247, 252);
        return Color.rgb(238, 250, 247);
    }

    private int seasonGroundColor() {
        if (season == 1) return Color.rgb(214, 241, 168);
        if (season == 2) return Color.rgb(235, 210, 145);
        if (season == 3) return Color.rgb(230, 239, 232);
        return Color.rgb(207, 235, 164);
    }

    private int seasonGroundLineColor() {
        if (season == 1) return Color.argb(80, 77, 145, 70);
        if (season == 2) return Color.argb(85, 153, 103, 51);
        if (season == 3) return Color.argb(80, 117, 149, 151);
        return Color.argb(80, 96, 153, 72);
    }

    private int[] seasonFlowerColors() {
        if (season == 1) {
            return new int[]{Color.rgb(255, 197, 58), Color.rgb(255, 128, 71), Color.rgb(255, 226, 119), Color.rgb(93, 187, 112)};
        }
        if (season == 2) {
            return new int[]{Color.rgb(214, 102, 55), Color.rgb(238, 154, 76), Color.rgb(187, 119, 58), Color.rgb(255, 199, 98)};
        }
        if (season == 3) {
            return new int[]{Color.rgb(214, 229, 238), Color.rgb(174, 204, 221), Color.rgb(255, 252, 246), Color.rgb(194, 217, 202)};
        }
        return new int[]{AppColors.ROSE, AppColors.CORAL, AppColors.GOLD, Color.rgb(255, 151, 174), Color.rgb(178, 229, 131)};
    }

    private void drawSeasonDetails(Canvas canvas) {
        paint.setStyle(Paint.Style.FILL);
        if (season == 1) {
            paint.setColor(Color.argb(100, 255, 226, 119));
            canvas.drawCircle(dp(42), dp(30), dp(9), paint);
            canvas.drawCircle(dp(59), dp(42), dp(5), paint);
        } else if (season == 2) {
            paint.setColor(Color.argb(120, 214, 102, 55));
            drawLeaf(canvas, dp(48), dp(48), 1);
            paint.setColor(Color.argb(110, 238, 154, 76));
            drawLeaf(canvas, dp(112), dp(30), -1);
        } else if (season == 3) {
            paint.setColor(Color.argb(150, 255, 255, 255));
            for (int i = 0; i < 6; i++) {
                float x = dp(42 + i * 34);
                float y = dp(26 + (i % 3) * 20);
                canvas.drawCircle(x, y, dp(2), paint);
            }
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
