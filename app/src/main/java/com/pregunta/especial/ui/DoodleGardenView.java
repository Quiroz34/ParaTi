package com.pregunta.especial.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Random;

public class DoodleGardenView extends View {
    public interface GardenListener {
        void onWateringApplied();
    }

    private static class Bee {
        float x, y;
        int state; // 0: To Flower, 1: Circling, 2: Landed, 3: Wandering, 4: To Hive
        int role; // 0: Worker, 1: Explorer, 2: Lazy
        int circleStyle; 
        float rotationDir;
        long stateStartTime;
        int targetFlowerIndex = -1;
        float targetX, targetY;
        float angle;
        float wingFlap;
        int direction = 1;
        float speedMult;
        float circleRadX, circleRadY;
        float noiseSeed;
        
        Bee(Random r, int w, int h) {
            x = r.nextFloat() * w;
            y = r.nextFloat() * (h/2f);
            speedMult = 0.6f + r.nextFloat() * 0.8f;
            circleRadX = dpStatic(10 + r.nextInt(15));
            circleRadY = circleRadX * (0.5f + r.nextFloat() * 0.5f);
            rotationDir = r.nextBoolean() ? 1f : -1f;
            circleStyle = r.nextInt(4);
            role = r.nextInt(3);
            noiseSeed = r.nextFloat() * 1000f;
            state = 3;
            stateStartTime = System.currentTimeMillis();
            targetX = r.nextFloat() * w;
            targetY = r.nextFloat() * (h/2f);
        }
        
        private static float dpStatic(float dp) {
            return dp * android.content.res.Resources.getSystem().getDisplayMetrics().density;
        }
    }

    private static class Firefly {
        float x, y, angle, blink;
        Firefly(Random r, int w, int h) {
            x = r.nextFloat() * w; y = r.nextFloat() * h;
            angle = r.nextFloat() * 360;
            blink = r.nextFloat() * 6.28f;
        }
        void update(float dt, int w, int h, Random r) {
            angle += (r.nextFloat() - 0.5f) * 120 * dt;
            float speed = 45 * dt;
            x += (float)Math.cos(Math.toRadians(angle)) * speed;
            y += (float)Math.sin(Math.toRadians(angle)) * speed;
            blink += dt * 3.5f;
            if (y < 0) y = h; if (y > h) y = 0;
        }
    }

    private static class FlowerInstance {
        float x, y;
        float depth; // 0 (front) to 1 (back)
        int type;
        int colorSeed;
        float windPhase;
        float flexibility;
        float scale;

        FlowerInstance(Random r, float fullW, float baseY, float density) {
            this.x = r.nextFloat() * fullW;
            this.depth = r.nextFloat();
            // Y position depends on depth + terrain height
            this.y = baseY; 
            this.type = r.nextInt(4);
            this.colorSeed = r.nextInt(4);
            this.windPhase = r.nextFloat() * (float)Math.PI * 2;
            this.flexibility = 0.7f + r.nextFloat() * 0.6f;
            this.scale = 0.5f + (1f - depth) * 0.35f; // Flores un poco más pequeñas
        }
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int growthDays = 0;
    private float visualGrowthDays = 0f;
    private ValueAnimator smoothGrowthAnimator;
    
    private boolean night;
    private boolean dry;
    private float wateringProgress;
    private ValueAnimator wateringAnimator;
    
    private float canX = -1, canY = -1;
    private boolean isDraggingCan = false;
    private float touchOffsetX, touchOffsetY;
    private GardenListener listener;
    private float manualWateringFactor = 0f;
    private ValueAnimator snapBackAnimator;
    private ValueAnimator tiltAnimator;
    private boolean hasMovedCan = false;
    private float lastTouchX, lastTouchY;

    private int weatherType = 0; 
    private float weatherIntensity = 0f;
    private float rainbowAlpha = 0f;
    private final List<float[]> raindrops = new ArrayList<>();
    private final List<float[]> snowflakes = new ArrayList<>();
    private final List<float[]> fallingLeaves = new ArrayList<>();
    private final List<float[]> springPetals = new ArrayList<>();
    private final List<Firefly> fireflies = new ArrayList<>();
    
    private boolean canStored = true;
    private float storageFactor = 1f; 
    private ValueAnimator storageAnimator;

    private final List<Bee> bees = new ArrayList<>();
    private final Random random = new Random();
    private long lastUpdate;
    private long startTime;
    private boolean lilacTheme = false;
    private boolean previewMode = false;
    private boolean manualWeatherOverride = false;

    // Pre-allocated objects
    private final Path groundPath = new Path();
    private final Path riverPath = new Path();
    private final Path mountainPath = new Path();
    private final Path treePath = new Path();
    private final Path hivePath = new Path();
    private final Path spoutPath = new Path();
    private final RectF rectF = new RectF();
    private final float[] flowerX = new float[61];
    private final float[] flowerY = new float[61];
    private float wateringAccumulator = 0f;
    private float visualDryFactor = -1f; // -1 significa que aún no se ha inicializado
    private int currentWmo = -1;
    private final List<Butterfly> butterflies = new ArrayList<>();
    private final List<FlowerInstance> flowerInstances = new ArrayList<>();
    private float frogJump = 0f;
    private ValueAnimator frogAnimator;
    private final Path snowPath = new Path();
    private final Path clipPath = new Path();
    private LinearGradient skyGradient;
    private int lastSkyTop, lastSkyBottom;

    public void setLilacTheme(boolean lilac) {
        this.lilacTheme = lilac;
        invalidate();
    }

    public void setPreviewMode(boolean previewMode) {
        this.previewMode = previewMode;
        requestLayout();
        invalidate();
    }

    public void setRealWeather(int wmoCode, boolean isDay) {
        this.manualWeatherOverride = true;
        this.night = !isDay;
        this.currentWmo = wmoCode;
        
        // Map WMO codes to our weather types
        if (wmoCode >= 71 && wmoCode <= 77) {
            weatherType = 3; // Snow
            weatherIntensity = 1f;
            rainbowAlpha = 0f;
        } else if (wmoCode >= 51 && wmoCode <= 82) {
            weatherType = 1; // Rain
            weatherIntensity = 1f;
            rainbowAlpha = 0f;
        } else if (wmoCode == 3) {
            weatherType = 0; // Overcast
            weatherIntensity = 0f;
            rainbowAlpha = 0f;
        } else {
            weatherType = 0; // Clear
            weatherIntensity = 0f;
            rainbowAlpha = 0f;
        }
        invalidate();
    }

    private float scrollX = 0f;
    private float lastScrollTouchX;
    private boolean isScrolling = false;
    private static final float MAX_GARDEN_WIDTH_FACTOR = 3.0f; 

    public DoodleGardenView(Context context) {
        super(context);
        paint.setDither(true);
        setWillNotDraw(false);
        startTime = System.currentTimeMillis();
        
        // Semilla fija (42) para que las partículas y el jardín sean siempre iguales en todas las vistas
        Random syncRandom = new Random(42);
        for(int i=0; i<50; i++) raindrops.add(new float[]{syncRandom.nextFloat(), syncRandom.nextFloat(), 0.6f + syncRandom.nextFloat()});
        for(int i=0; i<30; i++) snowflakes.add(new float[]{syncRandom.nextFloat(), syncRandom.nextFloat(), 0.2f + syncRandom.nextFloat() * 0.3f});
        for(int i=0; i<15; i++) fallingLeaves.add(new float[]{syncRandom.nextFloat(), syncRandom.nextFloat(), 0.1f + syncRandom.nextFloat() * 0.2f, syncRandom.nextFloat() * 360f});
        for(int i=0; i<20; i++) springPetals.add(new float[]{syncRandom.nextFloat(), syncRandom.nextFloat(), 0.15f + syncRandom.nextFloat() * 0.2f, syncRandom.nextFloat() * 360f});
        
        // Initializing 60 unique flower instances scattered naturally
        // Using a temporary width and baseY to generate initial layout
        // (Will be refined in onDraw if needed)
        float tempW = dpStatic(300) * MAX_GARDEN_WIDTH_FACTOR;
        float tempBaseY = dpStatic(135);
        for(int i=0; i<60; i++) {
            flowerInstances.add(new FlowerInstance(syncRandom, tempW, tempBaseY, 1f));
        }
    }

    private static float dpStatic(float dp) {
        return dp * android.content.res.Resources.getSystem().getDisplayMetrics().density;
    }

    public void setGardenListener(GardenListener listener) {
        this.listener = listener;
    }

    public void setFlowers(int flowers) {
        setGrowthDays(flowers * 4);
    }

    public void setGrowthDays(int growthDays) {
        setGrowthDays(growthDays, true);
    }

    public void setGrowthDays(int growthDays, boolean animate) {
        int target = Math.max(0, Math.min(growthDays, 120));
        if (!animate) {
            if (smoothGrowthAnimator != null) smoothGrowthAnimator.cancel();
            this.growthDays = target;
            visualGrowthDays = target;
            invalidate();
        } else {
            if (this.growthDays != target || (visualGrowthDays == 0 && target > 0)) {
                this.growthDays = target;
                animateSmoothGrowth(target);
            }
        }
    }

    private void animateSmoothGrowth(float target) {
        if (smoothGrowthAnimator != null) smoothGrowthAnimator.cancel();
        smoothGrowthAnimator = ValueAnimator.ofFloat(visualGrowthDays, target);
        smoothGrowthAnimator.setDuration(4000); 
        smoothGrowthAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        smoothGrowthAnimator.addUpdateListener(animation -> {
            visualGrowthDays = (float) animation.getAnimatedValue();
            invalidate();
        });
        smoothGrowthAnimator.start();
    }

    public void setNight(boolean night) {
        this.night = night;
        invalidate();
    }

    public void setDry(boolean dry) {
        this.dry = dry;
        // Si es la primera vez que se pone el estado, lo aplicamos sin animación
        if (visualDryFactor == -1f) {
            visualDryFactor = dry ? 1f : 0f;
        }
        invalidate();
    }

    public void water() {
        // Asegurar que la regadora sea visible al empezar a regar
        if (storageFactor > 0) {
            if (storageAnimator != null) storageAnimator.cancel();
            storageFactor = 0f;
            canStored = false;
        }

        if (wateringAnimator != null) {
            wateringAnimator.cancel();
            wateringProgress = 0f;
        }

        if (!isDraggingCan) {
            if (snapBackAnimator != null) snapBackAnimator.cancel();
            float startX = canX == -1 ? dp(24) : canX;
            float startY = canY == -1 ? dp(16) : canY;
            float midX = getWidth() / 2f - dp(50);
            float midY = dp(16);
            
            ValueAnimator moveAnimator = ValueAnimator.ofFloat(0f, 1f);
            moveAnimator.setDuration(600);
            moveAnimator.addUpdateListener(a -> {
                float t = (float) a.getAnimatedValue();
                canX = startX + (midX - startX) * t; canY = startY + (midY - startY) * t;
                invalidate();
            });
            moveAnimator.start();
            if (tiltAnimator != null) tiltAnimator.cancel();
            tiltAnimator = ValueAnimator.ofFloat(manualWateringFactor, 1f);
            tiltAnimator.setDuration(600);
            tiltAnimator.addUpdateListener(a -> {
                manualWateringFactor = (float) a.getAnimatedValue();
                invalidate();
            });
            tiltAnimator.start();
            
            postDelayed(() -> {
                if (!isDraggingCan) {
                    if (tiltAnimator != null) tiltAnimator.cancel();
                    tiltAnimator = ValueAnimator.ofFloat(manualWateringFactor, 0f);
                    tiltAnimator.setDuration(600);
                    tiltAnimator.addUpdateListener(a -> {
                        manualWateringFactor = (float) a.getAnimatedValue();
                        invalidate();
                    });
                    tiltAnimator.start();
                    animateCanBack();
                }
            }, 2000);
        }

        wateringAnimator = ValueAnimator.ofFloat(0f, 1f);
        wateringAnimator.setDuration(1500);
        wateringAnimator.addUpdateListener(animation -> {
            wateringProgress = (float) animation.getAnimatedValue();
            invalidate();
        });
        wateringAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                wateringProgress = 0f;
                invalidate();
            }
        });
        wateringAnimator.start();
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (previewMode) return false;
        float x = event.getX(); float y = event.getY();
        if (event.getAction() == MotionEvent.ACTION_DOWN) performClick();
        float totalWidth = getWidth() * MAX_GARDEN_WIDTH_FACTOR;
        float maxScroll = totalWidth - getWidth();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lastTouchX = x; lastTouchY = y; hasMovedCan = false;
                lastScrollTouchX = x;
                isScrolling = false;
                if (isInsideStorageIcon(x, y)) { toggleCanStorage(); return true; }
                if (isInsideFrog(x, y)) { jumpFrog(); return true; }
                if (!canStored && isInsideCan(x, y)) {
                    isDraggingCan = true;
                    if (canX == -1) { canX = dp(24); canY = dp(16); }
                    if (snapBackAnimator != null) snapBackAnimator.cancel();
                    touchOffsetX = x - canX; touchOffsetY = y - canY;
                    if (tiltAnimator != null) tiltAnimator.cancel();
                    tiltAnimator = ValueAnimator.ofFloat(manualWateringFactor, 1f);
                    tiltAnimator.setDuration(300);
                    tiltAnimator.addUpdateListener(a -> { manualWateringFactor = (float) a.getAnimatedValue(); invalidate(); });
                    tiltAnimator.start();
                    return true;
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if (isDraggingCan) {
                    float newX = x - touchOffsetX; float newY = y - touchOffsetY;
                    canX = Math.max(-dp(45), Math.min(newX, getWidth() - dp(80)));
                    canY = Math.max(-dp(45), Math.min(newY, getHeight() - dp(60)));
                    if (Math.abs(x - lastTouchX) > dp(3) || Math.abs(y - lastTouchY) > dp(3)) hasMovedCan = true;
                    invalidate(); return true;
                } else {
                    float dx = x - lastScrollTouchX;
                    if (Math.abs(dx) > dp(5)) isScrolling = true;
                    if (isScrolling) {
                        scrollX -= dx;
                        scrollX = Math.max(0, Math.min(scrollX, maxScroll));
                        lastScrollTouchX = x;
                        invalidate();
                        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                        return true;
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (isDraggingCan) {
                    isDraggingCan = false;
                    if (!hasMovedCan || canX > getWidth() * 0.10f) { if (listener != null) listener.onWateringApplied(); }
                    if (tiltAnimator != null) tiltAnimator.cancel();
                    tiltAnimator = ValueAnimator.ofFloat(manualWateringFactor, 0f);
                    tiltAnimator.setDuration(250);
                    tiltAnimator.addUpdateListener(a -> { manualWateringFactor = (float) a.getAnimatedValue(); invalidate(); });
                    tiltAnimator.start();
                    animateCanBack(); return true;
                }
                break;
        }
        return super.onTouchEvent(event);
    }

    private void toggleCanStorage() {
        canStored = !canStored;
        if (storageAnimator != null) storageAnimator.cancel();
        storageAnimator = ValueAnimator.ofFloat(storageFactor, canStored ? 1f : 0f);
        storageAnimator.setDuration(600);
        storageAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        storageAnimator.addUpdateListener(a -> { storageFactor = (float) a.getAnimatedValue(); invalidate(); });
        storageAnimator.start();
        if (!canStored) animateCanBack();
    }

    private boolean isInsideStorageIcon(float x, float y) { return x >= dp(5) && x <= dp(50) && y >= dp(5) && y <= dp(50); }

    private boolean isInsideFrog(float x, float y) {
        if (night) return false; // La rana duerme, no reacciona al tacto
        float currentBaseY = previewMode ? dp(135) : dp(230);
        float fx = dp(200) - scrollX;
        float fy = currentBaseY;
        // Hitbox más generosa para la ranita
        return x >= fx - dp(50) && x <= fx + dp(50) && y >= fy - dp(80) && y <= fy + dp(40);
    }

    private void jumpFrog() {
        if (frogAnimator != null && frogAnimator.isRunning()) return;
        frogAnimator = ValueAnimator.ofFloat(0f, -dp(40), 0f);
        frogAnimator.setDuration(600);
        frogAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        frogAnimator.addUpdateListener(a -> {
            frogJump = (float) a.getAnimatedValue();
            invalidate();
        });
        frogAnimator.start();
    }

    private void animateCanBack() {
        if (snapBackAnimator != null) snapBackAnimator.cancel();
        float startX = canX; float startY = canY;
        float destX = dp(24); float destY = dp(16);
        snapBackAnimator = ValueAnimator.ofFloat(0f, 1f);
        snapBackAnimator.setDuration(650);
        snapBackAnimator.addUpdateListener(animation -> {
            float t = (float) animation.getAnimatedValue();
            canX = startX + (destX - startX) * t; canY = startY + (destY - startY) * t;
            invalidate();
        });
        snapBackAnimator.start();
    }

    private boolean isInsideCan(float x, float y) {
        float curX = canX == -1 ? dp(24) : canX; float curY = canY == -1 ? dp(16) : canY;
        return x >= curX - dp(50) && x <= curX + dp(150) && y >= curY - dp(50) && y <= curY + dp(130);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int height = previewMode ? dp(175) : dp(320);
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // Clipping to rounded corners
        float radius = dp(28);
        clipPath.reset();
        rectF.set(0, 0, getWidth(), getHeight());
        clipPath.addRoundRect(rectF, radius, radius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clipPath);

        super.onDraw(canvas);
        float baseY = previewMode ? dp(135) : dp(230);
        long now = System.currentTimeMillis();
        if (lastUpdate == 0) lastUpdate = now;
        float dt = (now - lastUpdate) / 1000f;
        float totalT = (now - startTime) / 1000f;
        lastUpdate = now;

        float[] weights = getSeasonWeights();
        updateWeather(now);
        updateAndDrawButterflies(canvas, weights[0], dt);

        if (canX == -1) { canX = dp(24); canY = dp(16); }

        // Actualizar factor visual de sequedad (suavizado)
        if (visualDryFactor == -1f) visualDryFactor = dry ? 1f : 0f;
        float targetDry = dry ? 1f : 0f;
        if (visualDryFactor != targetDry) {
            float speed = dt * 1.5f;
            if (visualDryFactor < targetDry) visualDryFactor = Math.min(targetDry, visualDryFactor + speed);
            else visualDryFactor = Math.max(targetDry, visualDryFactor - speed);
        }

        drawPremiumSky(canvas, totalT, baseY);
        drawParallaxMountains(canvas, weights, baseY);
        drawBackgroundForest(canvas, weights, baseY);
        drawRainbow(canvas);

        canvas.save();
        canvas.translate(-scrollX, 0);
        
        float fullW = getWidth() * MAX_GARDEN_WIDTH_FACTOR;
        drawRiver(canvas, baseY);

        // --- 1. DIBUJAR FLORES (BASE FIJA PARA ANCLAJE) ---
        int[] colors = seasonFlowerColors();
        int totalToDraw = (int) (visualGrowthDays / 4) + 1;
        totalToDraw = Math.min(flowerInstances.size(), totalToDraw);
        
        for (int i = 0; i < totalToDraw; i++) {
            FlowerInstance f = flowerInstances.get(i);
            float py = getGroundY(f.x, fullW, baseY);
            
            // Inclinación elástica (Viento independiente)
            float swayAngle = (float) Math.sin(totalT * 1.3f * f.flexibility + f.windPhase) * 10f * f.flexibility;
            float growth = Math.max(0, Math.min(4, visualGrowthDays - (i * 4)));
            
            canvas.save();
            canvas.translate(f.x, py + dp(2)); // Base enterrada
            canvas.scale(f.scale, f.scale);
            canvas.rotate(swayAngle); 
            drawVariedPlant(canvas, 0, 0, colors[f.colorSeed % colors.length], growth, f.type);
            canvas.restore();
            
            // Posición para las abejas
            float plantH = (growth/4f * (f.type == 1 ? dp(42) : dp(28)));
            flowerX[i] = f.x + (float)Math.sin(Math.toRadians(-swayAngle)) * plantH; 
            flowerY[i] = (py + dp(2)) - (float)Math.cos(Math.toRadians(swayAngle)) * plantH;
        }

        // --- 2. DIBUJAR EL PASTO (ENCIMA DE LAS RAÍCES PARA ANCLAJE) ---
        paint.setStyle(Paint.Style.FILL);
        int normalColor = seasonGroundColor(weights);
        if (night) normalColor = darken(normalColor);
        int dryColor = Color.rgb(200, 160, 100);
        if (night) dryColor = darken(dryColor);
        paint.setColor(interpolateColor(normalColor, dryColor, visualDryFactor));
        
        groundPath.reset();
        groundPath.moveTo(0, baseY);
        for(int i=1; i<=10; i++) {
            float segmentW = fullW / 10f;
            float x = i * segmentW;
            float h = (i % 2 == 0) ? dp(25) : -dp(20); 
            groundPath.quadTo(x - segmentW/2f, baseY + h, x, baseY);
        }
        groundPath.lineTo(fullW, getHeight() + dp(40)); groundPath.lineTo(0, getHeight() + dp(40)); groundPath.close();
        canvas.drawPath(groundPath, paint);

        drawDetailedDecorations(canvas, baseY, weights);
        drawGroundDetails(canvas, fullW, baseY, weights);

        updateAndDrawBees(canvas, flowerX, flowerY, visualGrowthDays > 0, dt);
        drawRain(canvas, dt);
        drawSeasonalParticles(canvas, dt, totalT, weights);
        if (night && weatherIntensity < 0.3f) drawFireflies(canvas, dt);

        canvas.restore(); // Restaurar traslación de scroll

        if (!previewMode) {
            float finalCanX = canX * (1f - storageFactor) + (-dp(110) * storageFactor);
            float finalCanY = canY * (1f - storageFactor) + (dp(5) * storageFactor);
            
            canvas.save();
            if (isDraggingCan || manualWateringFactor > 0) {
                canvas.rotate(15 * manualWateringFactor, finalCanX + dp(50), finalCanY + dp(45));
            }
            drawPremiumWateringCan(canvas, finalCanX, finalCanY);
            canvas.restore();
            
            drawStorageHook(canvas);
            drawPremiumDroplets(canvas, finalCanX, finalCanY);
        }
        
        drawFlowerCounter(canvas);
        
        canvas.restore(); // Restaurar recorte
        postInvalidateDelayed(32);

    }

    private void drawParallaxMountains(Canvas canvas, float[] weights, float baseY) {
        paint.setStyle(Paint.Style.FILL);
        float pX = scrollX * 0.2f; 
        int baseM = night ? Color.rgb(15, 20, 35) : Color.rgb(160, 180, 190);
        
        // Otoño: Montañas más rojizas
        int autumnM = Color.rgb(140, 100, 80);
        int color = interpolateColor(baseM, autumnM, weights[2] * 0.6f);
        
        int snowM = Color.rgb(240, 245, 255);
        int finalM = interpolateColor(color, snowM, weights[3] * 0.7f); 
        
        paint.setColor(finalM);
        mountainPath.reset(); mountainPath.moveTo(-pX, baseY + dp(40));
        mountainPath.lineTo(dp(150)-pX, baseY - dp(180)); // Much taller
        mountainPath.lineTo(dp(300)-pX, baseY + dp(40));
        mountainPath.lineTo(dp(500)-pX, baseY - dp(220)); 
        mountainPath.lineTo(dp(750)-pX, baseY + dp(40));
        mountainPath.lineTo(dp(1000)-pX, baseY - dp(160)); 
        mountainPath.lineTo(dp(1300)-pX, baseY + dp(40));
        canvas.drawPath(mountainPath, paint);
        
        // Cumbres nevadas en invierno
        if (weights[3] > 0.3f) {
            paint.setColor(Color.WHITE);
            paint.setAlpha((int)(weights[3] * 255));
            snowPath.reset();
            snowPath.moveTo(dp(150)-pX, baseY - dp(180));
            snowPath.lineTo(dp(120)-pX, baseY - dp(150)); snowPath.lineTo(180*dp(1f)-pX, baseY - dp(150)); snowPath.close();
            canvas.drawPath(snowPath, paint);
            
            snowPath.reset();
            snowPath.moveTo(dp(500)-pX, baseY - dp(220));
            snowPath.lineTo(dp(450)-pX, baseY - dp(170)); snowPath.lineTo(dp(550)-pX, baseY - dp(170)); snowPath.close();
            canvas.drawPath(snowPath, paint);
            paint.setAlpha(255);
        }
    }

    private void drawBackgroundForest(Canvas canvas, float[] weights, float baseY) {
        float pX = scrollX * 0.4f; 
        Random r = new Random(123);
        paint.setStyle(Paint.Style.FILL);
        int springGreen = Color.rgb(40, 90, 50);
        int autumnOrange = Color.rgb(200, 100, 40);
        int winterGrey = Color.rgb(80, 90, 85);
        int forestColor = interpolateColor(springGreen, autumnOrange, weights[2]);
        forestColor = interpolateColor(forestColor, winterGrey, weights[3]);
        for(int i=0; i<15; i++) {
            float x = (i * dp(100) + r.nextFloat() * dp(50)) - pX;
            float y = baseY - dp(10) + r.nextFloat() * dp(20);
            float scale = 0.6f + r.nextFloat() * 0.5f;
            drawSimpleTree(canvas, x, y, scale, forestColor, weights[3]);
        }
    }

    private void drawSimpleTree(Canvas canvas, float x, float y, float s, int color, float winterWeight) {
        paint.setColor(Color.rgb(70, 50, 30)); 
        canvas.drawRect(x - dp(2)*s, y, x + dp(2)*s, y + dp(15)*s, paint);
        
        // En invierno profundo, los árboles del fondo pierden follaje
        if (winterWeight < 0.8f) {
            paint.setColor(color);
            treePath.reset(); treePath.moveTo(x, y - dp(35)*s); treePath.lineTo(x - dp(20)*s, y); treePath.lineTo(x + dp(20)*s, y); treePath.close();
            canvas.drawPath(treePath, paint);
        }
    }

    private void drawRiver(Canvas canvas, float baseY) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(130, 200, 255)); paint.setAlpha(120);
        riverPath.reset(); riverPath.moveTo(dp(500), baseY);
        riverPath.cubicTo(dp(650), baseY + dp(10), dp(700), baseY + dp(35), dp(750), getHeight());
        riverPath.lineTo(dp(950), getHeight());
        riverPath.cubicTo(dp(900), baseY + dp(35), dp(850), baseY + dp(10), dp(750), baseY); riverPath.close();
        canvas.drawPath(riverPath, paint);
    }

    private void drawDetailedDecorations(Canvas canvas, float baseY, float[] weights) {
        if (bees.size() >= 4) {
            float hx = dp(450); float hy = baseY - dp(90);
            paint.setStyle(Paint.Style.FILL); paint.setColor(Color.rgb(100, 70, 40));
            canvas.drawRect(hx - dp(60), hy - dp(10), hx + dp(10), hy, paint);
            paint.setColor(Color.rgb(255, 200, 50));
            hivePath.reset(); hivePath.moveTo(hx-dp(20), hy); hivePath.lineTo(hx+dp(20), hy); hivePath.lineTo(hx+dp(30), hy+dp(20)); hivePath.lineTo(hx+dp(20), hy+dp(45)); hivePath.lineTo(hx-dp(20), hy+dp(45)); hivePath.lineTo(hx-dp(30), hy+dp(20)); hivePath.close();
            canvas.drawPath(hivePath, paint);
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(2)); paint.setColor(Color.rgb(180, 140, 40));
            canvas.drawLine(hx-dp(25), hy+dp(15), hx+dp(25), hy+dp(15), paint); canvas.drawLine(hx-dp(22), hy+dp(30), hx+dp(22), hy+dp(30), paint);
            paint.setStyle(Paint.Style.FILL); paint.setColor(Color.rgb(80, 50, 20)); canvas.drawCircle(hx, hy+dp(25), dp(6), paint);
        }
        
        // Dibujar Rana Guardiana
        drawInteractiveFrog(canvas, dp(200), baseY);

        Random r = new Random(888);
        for(int i=0; i<8; i++) {
            float tx = dp(200) + i * dp(300) + r.nextFloat() * dp(100); float ty = baseY - dp(10);
            drawDetailedTree(canvas, tx, ty, 0.8f + r.nextFloat() * 0.4f, weights[3]);
        }
    }

    private void drawInteractiveFrog(Canvas canvas, float x, float y) {
        canvas.save();
        canvas.translate(x, y + frogJump);
        // Cuerpo de la rana
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(night ? Color.rgb(60, 100, 50) : Color.rgb(100, 180, 80));
        rectF.set(-dp(18), -dp(14), dp(18), dp(4));
        canvas.drawOval(rectF, paint);
        // Ojos
        if (night) {
            // Ojos cerrados (durmiendo)
            paint.setColor(Color.rgb(40, 70, 30));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            canvas.drawLine(-dp(14), -dp(12), -dp(4), -dp(12), paint);
            canvas.drawLine(dp(4), -dp(12), dp(14), -dp(12), paint);
        } else {
            paint.setColor(Color.WHITE);
            canvas.drawCircle(-dp(9), -dp(12), dp(6), paint);
            canvas.drawCircle(dp(9), -dp(12), dp(6), paint);
            paint.setColor(Color.BLACK);
            canvas.drawCircle(-dp(9), -dp(12), dp(3), paint);
            canvas.drawCircle(dp(9), -dp(12), dp(3), paint);
        }
        // Pequeña boca
        paint.setColor(night ? Color.rgb(40, 70, 30) : Color.rgb(60, 120, 50));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1.5f));
        rectF.set(-dp(6), -dp(5), dp(6), -dp(1));
        canvas.drawArc(rectF, 0, 180, false, paint);
        canvas.restore();
    }

    private void drawDetailedTree(Canvas canvas, float x, float y, float s, float winterWeight) {
        paint.setStyle(Paint.Style.FILL); paint.setColor(Color.rgb(90, 60, 40)); 
        canvas.drawRect(x - dp(4)*s, y - dp(40)*s, x + dp(4)*s, y + dp(5), paint);
        
        if (winterWeight < 0.9f) {
            paint.setColor(Color.rgb(60, 120, 50));
            if (winterWeight > 0.3f) paint.setColor(interpolateColor(Color.rgb(60, 120, 50), Color.rgb(100, 80, 50), winterWeight));
            canvas.drawCircle(x, y - dp(50)*s, dp(25)*s, paint); canvas.drawCircle(x - dp(15)*s, y - dp(40)*s, dp(20)*s, paint); canvas.drawCircle(x + dp(15)*s, y - dp(40)*s, dp(20)*s, paint);
        }
    }

    private void drawVariedPlant(Canvas canvas, float x, float y, int color, float growth, int type) {
        if (growth <= 0.1f) {
            paint.setStyle(Paint.Style.FILL); paint.setColor(Color.rgb(110, 85, 50));
            rectF.set(x - dp(6), y - dp(2), x + dp(6), y + dp(5));
            canvas.drawOval(rectF, paint); return;
        }
        int stemColor = dry ? Color.rgb(120, 100, 60) : (night ? Color.rgb(40, 80, 35) : Color.rgb(80, 140, 70));
        paint.setColor(stemColor);
        float h = (growth/4f * (type == 1 ? dp(42) : dp(28))); 
        
        paint.setStrokeWidth(dp(4)); 
        canvas.drawLine(x, y, x, y - h, paint);
        
        if (growth > 1.2f) {
            float f = Math.min(1f, (growth-1.2f)/2.8f);
            switch (type) {
                case 1: drawSunflower(canvas, x, y - h, f); break;
                case 2: drawTulip(canvas, x, y - h, color, f); break;
                case 3: drawLavender(canvas, x, y - h, f); break;
                default: drawPremiumBloom(canvas, x, y - h, color, f); break;
            }
        }
        if (growth > 1.5f) {
            float leafF = Math.min(1f, (growth - 1.5f) / 0.8f);
            drawPremiumLeaves(canvas, x, y - h * 0.4f, leafF, stemColor);
        }
    }

    private void drawSunflower(Canvas canvas, float x, float y, float f) {
        canvas.save(); canvas.scale(f*0.75f, f*0.75f, x, y);
        if (night) {
            paint.setColor(darken(Color.rgb(255, 200, 0)));
            rectF.set(x-dp(7), y-dp(18), x+dp(7), y+dp(2));
            canvas.drawOval(rectF, paint);
        } else {
            paint.setColor(Color.rgb(255, 200, 0));
            rectF.set(x-dp(3), y-dp(16), x+dp(3), y-dp(7));
            for(int i=0; i<12; i++) {
                canvas.save(); canvas.rotate(i*30, x, y); canvas.drawOval(rectF, paint); canvas.restore();
            }
            paint.setColor(Color.rgb(100, 70, 30)); canvas.drawCircle(x, y, dp(7), paint);
        }
        canvas.restore();
    }

    private void drawTulip(Canvas canvas, float x, float y, int color, float f) {
        canvas.save(); canvas.scale(f*0.85f, f*0.85f, x, y);
        paint.setColor(color);
        if (night) { rectF.set(x-dp(6), y-dp(14), x+dp(6), y); canvas.drawOval(rectF, paint); }
        else {
            Path p = new Path(); p.moveTo(x-dp(9), y-dp(14)); p.quadTo(x-dp(4), y, x, y); p.quadTo(x+dp(4), y, x+dp(9), y-dp(14)); p.quadTo(x, y-dp(4), x-dp(9), y-dp(14)); canvas.drawPath(p, paint);
        }
        canvas.restore();
    }

    private void drawLavender(Canvas canvas, float x, float y, float f) {
        canvas.save(); canvas.scale(f, f, x, y);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(night ? darken(AppColors.LILAC) : AppColors.LILAC);
        // Si es de noche, la lavanda se "cierra" (menos puntos y más juntos)
        int dots = night ? 3 : 5;
        float spacing = night ? dp(4) : dp(6);
        for(int i=0; i<dots; i++) {
            float dy = i * spacing;
            canvas.drawCircle(x, y - dy, dp(3.5f), paint);
            if (!night) {
                canvas.drawCircle(x - dp(3), y - dy + dp(2), dp(3), paint);
                canvas.drawCircle(x + dp(3), y - dy + dp(2), dp(3), paint);
            }
        }
        canvas.restore();
    }

    private void drawPremiumBloom(Canvas canvas, float x, float y, int color, float factor) {
        canvas.save(); canvas.scale(factor*0.85f, factor*0.85f, x, y);
        paint.setStyle(Paint.Style.FILL);
        if (night) { paint.setColor(darken(color)); rectF.set(x-dp(7), y-dp(16), x+dp(7), y+dp(2)); canvas.drawOval(rectF, paint); }
        else if (factor < 0.4f) { paint.setColor(darken(color)); canvas.drawCircle(x, y, dp(10), paint); }
        else {
            for (int i = 0; i < 6; i++) {
                float angle = i * 60; double rad = Math.toRadians(angle);
                float px = x + (float)Math.cos(rad) * dp(8); float py = y + (float)Math.sin(rad) * dp(8);
                RadialGradient grad = new RadialGradient(px, py, dp(15), new int[]{color, darken(color)}, null, Shader.TileMode.CLAMP);
                paint.setShader(grad); canvas.drawCircle(px, py, dp(10), paint);
            }
            paint.setShader(null); paint.setColor(Color.rgb(255, 235, 125)); canvas.drawCircle(x, y, dp(6), paint);
        }
        canvas.restore();
    }

    private void drawPremiumLeaves(Canvas canvas, float x, float y, float factor, int color) {
        paint.setColor(color); canvas.save(); canvas.scale(factor, factor, x, y);
        float angle = night ? 30 : 0;
        rectF.set(x - dp(14), y - dp(4), x - dp(2), y + dp(4));
        canvas.save(); canvas.rotate(angle, x-dp(4), y); canvas.drawOval(rectF, paint); canvas.restore();
        rectF.set(x + dp(2), y - dp(4), x + dp(14), y + dp(4));
        canvas.save(); canvas.rotate(-angle, x+dp(4), y); canvas.drawOval(rectF, paint); canvas.restore();
        canvas.restore();
    }

    private void drawGroundDetails(Canvas canvas, float fullW, float baseY, float[] weights) {
        Random r = new Random(42); paint.setStyle(Paint.Style.FILL);
        for(int i=0; i<30; i++) {
            float gx = r.nextFloat() * fullW; float gy = baseY + dp(5) + r.nextFloat() * dp(40);
            if (weights[2] > 0.2f) { paint.setColor(Color.rgb(160, 80, 40)); paint.setAlpha((int)(weights[2] * 180)); rectF.set(gx, gy, gx + dp(8), gy + dp(4)); canvas.drawOval(rectF, paint); }
            if (weights[1] > 0.4f || weights[2] > 0.4f) { paint.setColor(Color.rgb(130, 100, 70)); paint.setAlpha(60); rectF.set(gx, gy, gx + dp(15), gy + dp(6)); canvas.drawOval(rectF, paint); }
            if (weights[3] > 0.3f) { paint.setColor(Color.WHITE); paint.setAlpha((int)(weights[3] * 100)); canvas.drawRect(gx, gy, gx + dp(10), gy + dp(1.5f), paint); }
            if (weights[0] > 0.4f) { paint.setColor(Color.rgb(100, 180, 80)); paint.setAlpha((int)(weights[0] * 200)); canvas.drawCircle(gx, gy, dp(2), paint); canvas.drawCircle(gx+dp(2), gy+dp(1), dp(2), paint); }
        }
        paint.setAlpha(255);
    }

    private void drawSeasonalParticles(Canvas canvas, float dt, float totalT, float[] weights) {
        int w = (int)(getWidth() * MAX_GARDEN_WIDTH_FACTOR); int h = getHeight();
        if (weights[0] > 0) {
            paint.setStyle(Paint.Style.FILL); 
            paint.setColor(lilacTheme ? AppColors.LILAC_LIGHT : Color.rgb(255, 200, 220)); 
            paint.setAlpha((int)(weights[0] * 180));
            for (float[] p : springPetals) { p[1] = (p[1] + dt * p[2]) % 1.0f; p[0] = (p[0] + (float)Math.sin(totalT*0.8f + p[1]*8)*0.0015f) % 1.0f; canvas.drawCircle(p[0]*w, p[1]*h, dp(3), paint); }
        }
        if (weights[2] > 0) {
            paint.setStyle(Paint.Style.FILL);
            for (float[] l : fallingLeaves) { l[1] += dt * l[2]; l[0] += (float)Math.cos(totalT*0.5f + l[1]*5)*0.002f; l[3] += dt * 50f; if (l[1] > 1.0f) { l[1] = -0.1f; l[0] = random.nextFloat(); } canvas.save(); canvas.translate(l[0]*w, l[1]*h); canvas.rotate(l[3]); paint.setColor(Color.rgb(200, 100, 50)); paint.setAlpha((int)(weights[2] * 255)); rectF.set(-dp(6), -dp(3.5f), dp(6), dp(3.5f)); canvas.drawOval(rectF, paint); canvas.restore(); }
        }
        if (weights[3] > 0 || weatherType == 3) {
            paint.setStyle(Paint.Style.FILL); paint.setColor(Color.WHITE); 
            float alpha = (weatherType == 3) ? 1f : weights[3];
            paint.setAlpha((int)(alpha * 220));
            for (float[] s : snowflakes) { s[1] = (s[1] + dt * s[2] * 0.5f) % 1.0f; s[0] = (s[0] + (float)Math.sin(totalT + s[1]*10)*0.001f) % 1.0f; canvas.drawCircle(s[0]*w, s[1]*h, dp(2.5f), paint); }
        }
    }

    private float[] getSeasonWeights() {
        Calendar c = Calendar.getInstance(); int month = c.get(Calendar.MONTH); int day = c.get(Calendar.DAY_OF_MONTH); int daysInMonth = c.getActualMaximum(Calendar.DAY_OF_MONTH);
        float[] w = new float[4]; int s1, s2;
        if (month >= Calendar.MARCH && month <= Calendar.MAY) { s1 = 0; s2 = 1; } else if (month >= Calendar.JUNE && month <= Calendar.AUGUST) { s1 = 1; s2 = 2; } else if (month >= Calendar.SEPTEMBER && month <= Calendar.NOVEMBER) { s1 = 2; s2 = 3; } else { s1 = 3; s2 = 0; }
        if (day > daysInMonth - 10) { float trans = (day - (daysInMonth - 10)) / 10f; w[s1] = 1f - trans; w[s2] = trans; } else { w[s1] = 1f; }
        return w;
    }

    private void updateWeather(long now) {
        if (manualWeatherOverride) return;
        // Clima determinista sincronizado por minuto
        long minuteProgress = (now / 1000) % 60; // 0 a 59 segundos
        long bucket = now / 60000;
        Random timeRandom = new Random(bucket);
        
        float roll = timeRandom.nextFloat();
        if (roll < 0.15f) { // Lluvia (15% de probabilidad)
            weatherType = 1;
            // La intensidad sube los primeros 10s y baja los últimos 10s del minuto
            if (minuteProgress < 10) weatherIntensity = minuteProgress / 10f;
            else if (minuteProgress > 50) weatherIntensity = (60 - minuteProgress) / 10f;
            else weatherIntensity = 1f;
            rainbowAlpha = 0f;
        } else if (!night && roll < 0.25f) { // Arcoíris (10% de probabilidad)
            weatherType = 2;
            if (minuteProgress < 15) rainbowAlpha = minuteProgress / 15f;
            else if (minuteProgress > 45) rainbowAlpha = (60 - minuteProgress) / 15f;
            else rainbowAlpha = 1f;
            weatherIntensity = 0f;
        } else {
            weatherType = 0;
            weatherIntensity = 0f;
            rainbowAlpha = 0f;
        }
    }

    private void drawRain(Canvas canvas, float dt) {
        if (weatherIntensity <= 0) return;
        // Color más oscuro si es tormenta (intensidad alta)
        int rainColor = (weatherIntensity > 0.8f) ? Color.rgb(140, 180, 255) : Color.rgb(180, 220, 255);
        paint.setColor(rainColor); paint.setStrokeWidth(dp(2f)); paint.setAlpha((int)(weatherIntensity * 140));
        int w = (int)(getWidth() * MAX_GARDEN_WIDTH_FACTOR); int h = getHeight();
        for (float[] drop : raindrops) { drop[1] = (drop[1] + dt * drop[2]) % 1.0f; canvas.drawLine(drop[0]*w, drop[1]*h, drop[0]*w - dp(2.5f), drop[1]*h + dp(12), paint); }
    }

    private void drawRainbow(Canvas canvas) {
        if (rainbowAlpha <= 0) return;
        float cx = getWidth() / 2f; float cy = dp(145); paint.setStyle(Paint.Style.STROKE);
        int[] colors = {Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.BLUE, Color.MAGENTA};
        for(int i=0; i<colors.length; i++) { paint.setColor(colors[i]); paint.setAlpha((int)(rainbowAlpha * 35)); paint.setStrokeWidth(dp(7)); rectF.set(cx - dp(130 + i*7), cy - dp(110 + i*7), cx + dp(130 + i*7), cy + dp(90)); canvas.drawArc(rectF, 180, 180, false, paint); }
    }

    private void drawStorageHook(Canvas canvas) {
        float x = dp(15); float y = dp(15); paint.setStyle(Paint.Style.FILL); paint.setColor(Color.argb(60, 0, 0, 0)); canvas.drawCircle(x + dp(12), y + dp(12), dp(20), paint);
        paint.setColor(Color.WHITE); paint.setAlpha(180); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(3)); rectF.set(x + dp(5), y + dp(5), x + dp(19), y + dp(19)); canvas.drawArc(rectF, 0, 360, false, paint); canvas.drawLine(x + dp(12), y + dp(2), x + dp(12), y + dp(8), paint);
    }

    private float getHourFactor() {
        Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);
        float time = hour + (minute / 60f);
        
        // 0.0 a 1.0 representando el ciclo (5am a 9pm para mayor detalle de transicion)
        if (time < 5) return 1f; // Noche profunda
        if (time < 7) return 1f - (time - 5) / 2f; // Amanecer (1 a 0)
        if (time < 17) return 0f; // Dia pleno (0)
        if (time < 20) return (time - 17) / 3f; // Atardecer (0 a 1)
        return 1f; // Noche (1)
    }

    private void drawPremiumSky(Canvas canvas, float totalT, float baseY) {
        float hf = getHourFactor(); 
        
        // Paletas expandidas
        int dayCTop = Color.rgb(60, 140, 255); 
        int dayCBottom = Color.rgb(180, 235, 255);
        int sunsetCTop = Color.rgb(255, 100, 40);
        int sunsetCBottom = Color.rgb(255, 180, 100);
        int nightCTop = Color.rgb(10, 15, 35);
        int nightCBottom = Color.rgb(25, 35, 70);
        
        int topColor, bottomColor;
        if (hf < 0.5f) { // De Dia/Amanecer a Atardecer
            topColor = interpolateColor(dayCTop, sunsetCTop, hf * 2f);
            bottomColor = interpolateColor(dayCBottom, sunsetCBottom, hf * 2f);
        } else { // De Atardecer a Noche
            topColor = interpolateColor(sunsetCTop, nightCTop, (hf - 0.5f) * 2f);
            bottomColor = interpolateColor(sunsetCBottom, nightCBottom, (hf - 0.5f) * 2f);
        }

        if (currentWmo == 3) { // Overcast
            topColor = Color.rgb(120, 130, 150);
            bottomColor = Color.rgb(160, 170, 190);
        }

        LinearGradient skyGrad = new LinearGradient(0, 0, 0, baseY + dp(120), topColor, bottomColor, Shader.TileMode.CLAMP);
        paint.setShader(skyGrad);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
        paint.setShader(null);
        
        // Movimiento Orbital
        float orbitProgress = hf; // 0 dia, 1 noche
        if (night) drawNightSky(canvas, totalT, baseY, orbitProgress); 
        else drawDaySky(canvas, totalT, orbitProgress);
    }

    private void drawDaySky(Canvas canvas, float t, float orbit) {
        if (currentWmo != 3) {
            // El sol baja segun el atardecer (orbit 0 -> 1)
            float sunX = getWidth() - dp(60);
            float sunY = dp(60) + (orbit * dp(200)); 
            
            paint.setColor(Color.rgb(255, 240, 140)); 
            paint.setAlpha((int)(140 * (1f - orbit))); 
            canvas.drawCircle(sunX, sunY, dp(35), paint);
            paint.setColor(Color.WHITE); paint.setAlpha((int)(80 * (1f - orbit)));
            canvas.drawCircle(sunX, sunY, dp(15), paint);
        }
        
        // Nubes con movimiento autónomo mucho más lento
        paint.setColor(Color.WHITE); paint.setAlpha(currentWmo == 3 ? 140 : 60); 
        float cloudSpeed = dp(6); // Reducido de 15 a 6 para mayor calma
        drawSoftCloud(canvas, (t * cloudSpeed) % (getWidth() + dp(200)) - dp(100), dp(55), dp(55));
        drawSoftCloud(canvas, (t * cloudSpeed * 0.7f + dp(150)) % (getWidth() + dp(200)) - dp(100), dp(100), dp(40));
        drawSoftCloud(canvas, (getWidth() - (t * cloudSpeed * 0.4f)) % (getWidth() + dp(200)) - dp(100), dp(140), dp(45));
    }

    private void drawNightSky(Canvas canvas, float t, float baseY, float orbit) {
        if (weatherIntensity > 0) { paint.setStyle(Paint.Style.FILL); paint.setColor(Color.rgb(40, 45, 60)); paint.setAlpha((int)(weatherIntensity * 200)); drawSoftCloud(canvas, getWidth() * 0.4f, dp(40), dp(80)); drawSoftCloud(canvas, getWidth() * 0.8f, dp(35), dp(65)); }
        
        // La luna sube segun el orbit (0 -> 1)
        float mx = getWidth() - dp(55); 
        float my = dp(250) - (orbit * dp(200)); // Viene de abajo
        
        float visibility = orbit; // Mas visible cuanto mas noche es
        
        paint.setStyle(Paint.Style.FILL);
        RadialGradient moonGlow = new RadialGradient(mx, my, dp(80), new int[]{Color.argb((int)(80 * visibility * (1f - weatherIntensity)), 220, 230, 255), Color.TRANSPARENT}, null, Shader.TileMode.CLAMP);
        paint.setShader(moonGlow); canvas.drawCircle(mx, my, dp(80), paint); paint.setShader(null); 
        
        paint.setColor(Color.rgb(255, 255, 235)); paint.setAlpha((int)(255 * visibility * (1f - weatherIntensity))); 
        canvas.drawCircle(mx, my, dp(20), paint); 
        paint.setColor(Color.rgb(25, 30, 60)); paint.setAlpha((int)(255 * visibility * (1f - weatherIntensity))); 
        canvas.drawCircle(mx - dp(9), my - dp(5), dp(18), paint);
        
        Random r = new Random(77); for (int i = 0; i < 40; i++) {
            float sx = r.nextFloat() * getWidth(); float sy = r.nextFloat() * baseY; paint.setColor(Color.WHITE); 
            float twinkle = (float)(Math.sin(t * 2.5 + i) * 0.5 + 0.5);
            paint.setAlpha((int)((50 + twinkle * 205) * visibility * (1f - weatherIntensity))); 
            canvas.drawCircle(sx, sy, dp(1.3f), paint); 
        }
        drawCancerConstellation(canvas, t);
    }

    private void drawFireflies(Canvas canvas, float dt) {
        int h = getHeight();
        if (fireflies.size() < 10) { while(fireflies.size() < 10) fireflies.add(new Firefly(random, getWidth(), h)); }
        paint.setStyle(Paint.Style.FILL);
        for (Firefly f : fireflies) { f.update(dt, getWidth(), h, random); float alpha = (float)(Math.sin(f.blink) * 0.5 + 0.5) * (1f - weatherIntensity); paint.setColor(Color.YELLOW); paint.setAlpha((int)(alpha * 200)); canvas.drawCircle(f.x, f.y, dp(2.5f), paint); paint.setAlpha((int)(alpha * 40)); canvas.drawCircle(f.x, f.y, dp(6), paint); }
    }

    private void drawCancerConstellation(Canvas canvas, float t) {
        float cx = getWidth() * 0.25f; float cy = dp(65); float[][] stars = {{cx, cy}, {cx - dp(22), cy - dp(28)}, {cx + dp(28), cy - dp(18)}, {cx - dp(6), cy + dp(32)}, {cx - dp(12), cy + dp(58)}}; paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(1.2f)); paint.setColor(Color.WHITE); paint.setAlpha((int)(35 * (1f - weatherIntensity))); canvas.drawLine(stars[0][0], stars[0][1], stars[1][0], stars[1][1], paint); canvas.drawLine(stars[0][0], stars[0][1], stars[2][0], stars[2][1], paint); canvas.drawLine(stars[0][0], stars[0][1], stars[3][0], stars[3][1], paint); canvas.drawLine(stars[3][0], stars[3][1], stars[4][0], stars[4][1], paint); paint.setStyle(Paint.Style.FILL); for (int i = 0; i < stars.length; i++) { paint.setAlpha((int)((140 + Math.sin(t * 4.5 + i) * 115) * (1f - weatherIntensity))); canvas.drawCircle(stars[i][0], stars[i][1], dp(2.5f), paint); }
    }

    private void drawSoftCloud(Canvas canvas, float x, float y, float size) { canvas.drawCircle(x, y, size * 0.5f, paint); canvas.drawCircle(x + size * 0.4f, y + size * 0.1f, size * 0.4f, paint); canvas.drawCircle(x - size * 0.35f, y + size * 0.05f, size * 0.35f, paint); }

    private void drawPremiumWateringCan(Canvas canvas, float x, float y) {
        paint.setStyle(Paint.Style.FILL); int baseColor = Color.rgb(85, 185, 205); RadialGradient grad = new RadialGradient(x + dp(45), y + dp(45), dp(55), new int[]{Color.rgb(130, 230, 250), baseColor}, null, Shader.TileMode.CLAMP); paint.setShader(grad); rectF.set(x + dp(10), y + dp(25), x + dp(82), y + dp(68)); canvas.drawRoundRect(rectF, dp(16), dp(16), paint); paint.setShader(null); paint.setColor(baseColor); spoutPath.reset(); spoutPath.moveTo(x + dp(78), y + dp(36)); spoutPath.lineTo(x + dp(118), y + dp(21)); spoutPath.lineTo(x + dp(123), y + dp(36)); spoutPath.lineTo(x + dp(78), y + dp(51)); spoutPath.close(); canvas.drawPath(spoutPath, paint); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(6.5f)); paint.setColor(Color.rgb(65, 155, 175)); rectF.set(x - dp(6), y + dp(26), x + dp(32), y + dp(66)); canvas.drawArc(rectF, 90, 180, false, paint);
    }

    private void drawPremiumDroplets(Canvas canvas, float sx, float sy) {
        if (storageFactor > 0.1f) { wateringProgress = 0f; manualWateringFactor = 0f; }
        
        boolean isWatering = (wateringProgress > 0f || isDraggingCan || manualWateringFactor > 0.1f);
        if (!isWatering) {
            wateringAccumulator = 0f;
            return;
        }

        // Si estamos regando, acumulamos tiempo para quitar la sequedad automáticamente
        if (dry) {
            wateringAccumulator += 0.033f; // Aproximadamente 1 frame a 30fps
            if (wateringAccumulator > 5.0f) { // 5 segundos de riego continuo
                if (listener != null) {
                    listener.onWateringApplied();
                    wateringAccumulator = 0f;
                }
            }
        }

        float progress = (isDraggingCan || manualWateringFactor > 0) ? (System.currentTimeMillis() % 800) / 800f : wateringProgress; 
        paint.setStyle(Paint.Style.FILL); 
        paint.setColor(Color.rgb(155, 225, 255)); 
        paint.setAlpha(170); 
        float startX = sx + dp(118); 
        float startY = sy + dp(26); 
        for (int i = 0; i < 9; i++) { 
            float p = (progress + i * 0.11f) % 1f; 
            float dy = p * dp(85); 
            float dx = (float)Math.sin(p * 11 + i) * dp(6); 
            canvas.drawCircle(startX + dx, startY + dy, dp(3.5f), paint); 
        }
    }

    private void updateAndDrawBees(Canvas canvas, float[] flowerX, float[] flowerY, boolean hasPlants, float dt) {
        if (night || dry || !hasPlants) { bees.clear(); return; }
        int targetBees = 3; if (flowerX.length > 5) targetBees = 5; if (flowerX.length > 15) targetBees = 8; if (flowerX.length > 30) targetBees = 12;
        while (bees.size() < targetBees) { bees.add(new Bee(random, (int)(getWidth() * MAX_GARDEN_WIDTH_FACTOR), getHeight())); }
        for (Bee bee : bees) { updateBee(bee, flowerX, flowerY, dt); drawPremiumBee(canvas, bee); }
    }

    private void updateBee(Bee bee, float[] flowerX, float[] flowerY, float dt) {
        long now = System.currentTimeMillis(); long elapsed = now - bee.stateStartTime; bee.wingFlap = (now % 70) / 70f; float hiveX = dp(450); float hiveY = dp(65); float wanderX = (float)Math.sin(now/700f + bee.hashCode()) * dp(15); float wanderY = (float)Math.cos(now/800f + bee.hashCode()) * dp(12);
        if (bee.state == 4) { float dx = hiveX - bee.x; float dy = hiveY - bee.y; float dist = (float) Math.sqrt(dx * dx + dy * dy); if (dist < dp(8)) { bee.state = 3; bee.stateStartTime = now; bee.targetX = hiveX + (random.nextBoolean() ? dp(150) : -dp(150)); } else { float speed = dp(170) * dt * bee.speedMult; bee.x += (dx / dist) * speed + wanderX*0.1f; bee.y += (dy / dist) * speed + wanderY*0.1f; bee.direction = dx > 0 ? 1 : -1; } }
        else if (bee.state == 3) { float dx = (bee.targetX) - bee.x; float dy = (bee.targetY) - bee.y; float dist = (float) Math.sqrt(dx * dx + dy * dy); if (dist < dp(15) || elapsed > (bee.role == 2 ? 8000 : 4000)) { float roll = random.nextFloat(); if (flowerX.length > 0 && roll < (bee.role == 0 ? 0.9f : 0.4f)) { bee.state = 0; bee.targetFlowerIndex = random.nextInt(flowerX.length); } else if (bees.size() >= 4 && roll < 0.2f) { bee.state = 4; } else { float range = getWidth() * MAX_GARDEN_WIDTH_FACTOR; bee.targetX = random.nextFloat() * range; bee.targetY = dp(30) + random.nextFloat() * dp(80); } bee.stateStartTime = now; } else { float speed = dp(110) * dt * bee.speedMult; if (bee.role == 2) speed *= 0.6f; bee.x += (dx / dist) * speed + wanderX*0.1f; bee.y += (dy / dist) * speed + wanderY*0.1f; bee.direction = dx > 0 ? 1 : -1; } }
        else if (bee.state == 0) { if (bee.targetFlowerIndex == -1 || bee.targetFlowerIndex >= flowerX.length) { bee.state = 3; bee.stateStartTime = now; return; } float tx = flowerX[bee.targetFlowerIndex]; float ty = flowerY[bee.targetFlowerIndex] - dp(28); float dx = tx - bee.x; float dy = ty - bee.y; float dist = (float) Math.sqrt(dx * dx + dy * dy); if (dist < dp(8)) { bee.state = 1; bee.stateStartTime = now; if (random.nextFloat() < 0.2f) { bee.state = 2; } } else { float speed = dp(160) * dt * bee.speedMult; if (bee.role == 1) speed *= 1.2f; bee.x += (dx / dist) * speed + wanderX*0.1f; bee.y += (dy / dist) * speed + wanderY*0.1f; bee.direction = dx > 0 ? 1 : -1; } }
        else if (bee.state == 1) { if (bee.targetFlowerIndex == -1 || bee.targetFlowerIndex >= flowerX.length) { bee.state = 3; bee.stateStartTime = now; return; } float tx = flowerX[bee.targetFlowerIndex]; float ty = flowerY[bee.targetFlowerIndex] - dp(28); bee.angle += dt * (8f + bee.speedMult * 4) * bee.rotationDir; float cx, cy; switch(bee.circleStyle) { case 1: cx = (float)Math.cos(bee.angle) * bee.circleRadX; cy = (float)Math.sin(bee.angle) * (bee.circleRadY * 0.5f); break; case 2: cx = (float)Math.sin(bee.angle) * bee.circleRadX; cy = (float)Math.sin(bee.angle * 2) * (bee.circleRadY * 0.5f); break; case 3: cx = (float)Math.sin(now/100f + bee.noiseSeed) * dp(5); cy = (float)Math.cos(now/120f + bee.noiseSeed) * dp(5) - dp(5); break; default: cx = (float)Math.cos(bee.angle) * bee.circleRadX; cy = (float)Math.sin(bee.angle) * bee.circleRadX; break; } bee.x = tx + cx + wanderX*0.1f; bee.y = ty + cy + wanderY*0.1f; bee.direction = (cx > 0 ? 1 : -1); long limit = (bee.role == 2) ? 3500 : 1500; if (elapsed > limit + random.nextInt(2000)) { if (random.nextFloat() < 0.8f) bee.state = 2; else bee.state = 3; bee.stateStartTime = now; } }
        else if (bee.state == 2) { if (bee.targetFlowerIndex == -1 || bee.targetFlowerIndex >= flowerX.length) { bee.state = 3; bee.stateStartTime = now; return; } float tx = flowerX[bee.targetFlowerIndex]; float ty = flowerY[bee.targetFlowerIndex] - dp(6); bee.x = tx + (float)Math.sin(now/200f)*dp(1); bee.y = ty + (float)Math.cos(now/200f)*dp(1); bee.wingFlap = (now % 300) / 300f; long landTime = (bee.role == 2) ? 6000 : 2500; if (elapsed > landTime + random.nextInt(3000)) { bee.state = 3; bee.stateStartTime = now; } }
    }

    private void drawPremiumBee(Canvas canvas, Bee bee) {
        canvas.save(); canvas.translate(bee.x, bee.y); float finalScale = 0.70f * (1f - weatherIntensity); canvas.scale(bee.direction * finalScale, finalScale); paint.setStyle(Paint.Style.FILL); paint.setColor(Color.WHITE); paint.setAlpha(160); float flap = (float)Math.sin(bee.wingFlap * Math.PI * 2) * dp(4.5f); rectF.set(-dp(9), -dp(13) + flap, 0, -dp(2) + flap); canvas.drawOval(rectF, paint); rectF.set(0, -dp(13) - flap, dp(9), -dp(2) - flap); canvas.drawOval(rectF, paint); paint.setAlpha(255); RadialGradient beeGrad = new RadialGradient(0, 0, dp(11), new int[]{Color.rgb(255, 235, 100), Color.rgb(225, 190, 50)}, null, Shader.TileMode.CLAMP); paint.setShader(beeGrad); rectF.set(-dp(9), -dp(7), dp(9), dp(7)); canvas.drawOval(rectF, paint); paint.setShader(null); paint.setColor(Color.rgb(65, 55, 45)); canvas.drawRect(-dp(3.5f), -dp(7), -dp(1), dp(7), paint); canvas.drawRect(dp(1.5f), -dp(7), dp(4), dp(7), paint); canvas.drawCircle(dp(6), -dp(1.5f), dp(2.2f), paint); canvas.restore();
    }

    private void updateAndDrawButterflies(Canvas canvas, float springWeight, float dt) {
        if (previewMode || springWeight < 0.2f) { butterflies.clear(); return; }
        int target = 3;
        while(butterflies.size() < target) butterflies.add(new Butterfly(random, getWidth(), getHeight()));
        for(Butterfly b : butterflies) { b.update(dt, getWidth(), getHeight(), random); drawButterfly(canvas, b); }
    }

    private void drawButterfly(Canvas canvas, Butterfly b) {
        canvas.save(); canvas.translate(b.x, b.y);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(b.color);
        float wing = (float)Math.sin(System.currentTimeMillis()/100f) * dp(8);
        rectF.set(-dp(10), -dp(8), -dp(1), dp(8)-wing); canvas.drawOval(rectF, paint);
        rectF.set(dp(1), -dp(8), dp(10), dp(8)-wing); canvas.drawOval(rectF, paint);
        canvas.restore();
    }

    private static class Butterfly {
        float x, y, angle;
        int color;
        Butterfly(Random r, int w, int h) {
            x = r.nextFloat()*w; y = r.nextFloat()*h/2; angle = r.nextFloat()*360;
            int[] colors = {Color.YELLOW, Color.CYAN, Color.rgb(255, 150, 200)};
            color = colors[r.nextInt(colors.length)];
        }
        void update(float dt, int w, int h, Random r) {
            angle += (r.nextFloat()-0.5f)*100*dt;
            float s = dpStatic(60)*dt;
            x += (float)(Math.cos(Math.toRadians(angle))*s); y += (float)(Math.sin(Math.toRadians(angle))*s);
            if(x<0) x=w; if(x>w) x=0; if(y<0) y=h/2f; if(y>h/2f) y=0;
        }
        private static float dpStatic(float dp) { return dp * android.content.res.Resources.getSystem().getDisplayMetrics().density; }
    }

    private int interpolateColor(int a, int b, float f) {
        float[] hsvA = new float[3]; float[] hsvB = new float[3]; Color.colorToHSV(a, hsvA); Color.colorToHSV(b, hsvB);
        for(int i=0; i<3; i++) hsvA[i] = hsvA[i] + (hsvB[i] - hsvA[i]) * f; return Color.HSVToColor(hsvA);
    }

    private float getGroundY(float x, float fullW, float baseY) {
        float segW = fullW / 10f;
        int idx = (int)(x / segW);
        float t = (x % segW) / segW;
        // Match groundPath logic with more extreme heights
        float h = (idx % 2 == 1) ? dp(25) : -dp(20); 
        return baseY + (2 * (1 - t) * t * h) + dp(1); // Slightly lowered to bury the stem
    }

    private int seasonGroundColor(float[] w) {
        int spring = Color.rgb(170, 220, 120); int summer = Color.rgb(190, 220, 100); int autumn = Color.rgb(180, 150, 90); int winter = Color.rgb(200, 220, 210);
        int c1 = interpolateColor(spring, summer, w[1]); int c2 = interpolateColor(c1, autumn, w[2]); return interpolateColor(c2, winter, w[3]);
    }

    private int[] seasonFlowerColors() { 
        if (lilacTheme) return new int[]{AppColors.LILAC, AppColors.LILAC_LIGHT, AppColors.GOLD, Color.rgb(200, 180, 255)};
        return new int[]{AppColors.ROSE, AppColors.CORAL, AppColors.GOLD, Color.rgb(255, 120, 150)}; 
    }

    private void drawFlowerCounter(Canvas canvas) {
        int fullFlowers = (int) (visualGrowthDays / 4);
        String stageEmoji = "";
        int stage = (int)(visualGrowthDays % 4);
        if (stage == 1) stageEmoji = "🌱";
        else if (stage == 2) stageEmoji = "🌿";
        else if (stage == 3) stageEmoji = "🌷";
        
        String text = "Flores: " + fullFlowers + " " + stageEmoji;
        
        paint.setTextSize(dp(14f));
        paint.setTypeface(android.graphics.Typeface.create("sans-serif-rounded", android.graphics.Typeface.BOLD));
        float textWidth = paint.measureText(text);
        float padding = dp(12);
        float w = textWidth + padding * 2;
        float h = dp(32);
        
        float x = getWidth() - w - dp(16);
        float y = dp(16);
        
        // Background Pill (Glass style)
        rectF.set(x, y, x + w, y + h);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(160, 255, 255, 255));
        canvas.drawRoundRect(rectF, h/2f, h/2f, paint);
        
        // Text
        paint.setColor(AppColors.TEAL);
        canvas.drawText(text, x + padding, y + h/2f + dp(5), paint);
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private float dp(float value) { return value * getResources().getDisplayMetrics().density; }
    private int darken(int color) { float[] hsv = new float[3]; Color.colorToHSV(color, hsv); hsv[2] *= 0.75f; return Color.HSVToColor(hsv); }
}
