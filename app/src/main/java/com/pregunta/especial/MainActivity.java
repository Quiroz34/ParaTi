package com.pregunta.especial;

import android.app.Activity;
import android.app.AlertDialog;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.pregunta.especial.data.Content;
import com.pregunta.especial.game.LockCode;
import com.pregunta.especial.game.MemoryDeck;
import com.pregunta.especial.game.MissionStep;
import com.pregunta.especial.ui.Animations;
import com.pregunta.especial.ui.AppColors;
import com.pregunta.especial.ui.BirthdayFireworksView;
import com.pregunta.especial.ui.DoodleGardenView;
import com.pregunta.especial.ui.DoodleMascotView;
import com.pregunta.especial.ui.DoodleWheelView;
import com.pregunta.especial.ui.FloatingHeartsView;
import com.pregunta.especial.ui.MissionProgressView;
import com.pregunta.especial.ui.RoundedPhotoView;
import com.pregunta.especial.ui.UiKit;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.text.SimpleDateFormat;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import static com.pregunta.especial.ui.AppColors.CORAL;
import static com.pregunta.especial.ui.AppColors.GOLD;
import static com.pregunta.especial.ui.AppColors.INK;
import static com.pregunta.especial.ui.AppColors.ROSE;
import static com.pregunta.especial.ui.AppColors.SKY;
import static com.pregunta.especial.ui.AppColors.TEAL;

public class MainActivity extends Activity {
    private interface TextCallback {
        void onText(String value);
    }

    private static final String PREFS = "para_ti_progress";
    private static final String KEY_FINAL_UNLOCKED = "final_unlocked";
    private static final String KEY_YES_ANSWERED = "yes_answered";
    private static final String KEY_YES_AT = "yes_at";
    private static final String KEY_GARDEN_BONUS = "garden_bonus";
    private static final String KEY_GARDEN_WATERED_DAY = "garden_watered_day";
    private static final String KEY_SOUND = "sound";
    private static final String KEY_VIBRATION = "vibration";
    private static final String KEY_SECRET_FOUND = "secret_found";
    private static final String KEY_BIRTHDAY_UNLOCKED_DAY = "birthday_unlocked_day";
    private static final String KEY_BIRTHDAY_GATE_DONE = "birthday_gate_done";
    private static final String KEY_MEMORIES = "memories_json";
    private static final String KEY_MEMORIES_BACKUP = "memories_json_backup";
    private static final String KEY_PARTNER_NAME = "partner_name";
    private static final String KEY_START_AT = "start_at";
    private static final String KEY_DIARY = "diary_json";
    private static final String KEY_THEME_LILAC = "theme_lilac";
    private static final int REQUEST_PICK_PHOTO = 704;
    private static final int BIRTHDAY_MONTH = Calendar.JULY;
    private static final int BIRTHDAY_DAY = 9;

    private final Random random = new Random();
    private int openedCards = 0;
    private int firstMemoryIndex = -1;
    private int matchedPairs = 0;
    private int wheelSpins = 0;
    private int foundLights = 0;
    private String lockInput = "";
    private Button noButton;
    private Button sealedButton;
    private Button wheelNextButton;
    private DoodleWheelView wheelView;
    private TextView memoryStatus;
    private TextView wheelReason;
    private TextView wheelStatus;
    private TextView lightStatus;
    private TextView lockDisplay;
    private final TextView[] memoryTiles = new TextView[6];
    private final String[] memoryValues = new String[6];
    private int activeStep = 0;
    private int secretTaps = 0;
    private UiKit ui;
    private ToneGenerator tone;
    private final List<View> screenHistory = new ArrayList<>();
    private final ExecutorService photoLoader = Executors.newFixedThreadPool(2);
    private final ExecutorService photoSaver = Executors.newSingleThreadExecutor();
    private android.media.MediaPlayer backgroundMusic;
    private View currentScreen;
    private final List<LinearLayout> tabSubHistory = new ArrayList<>();
    private DoodleGardenView activeGardenView;
    private int realWmoCode = -1;
    private boolean realIsDay = true;
    
    private static final int TAB_HOME = 0;
    private static final int TAB_DIARY = 1;
    private static final int TAB_ALBUM = 2;
    private static final int TAB_SETTINGS = 3;
    private int activeTab = -1;
    private FrameLayout contentContainer;
    private LinearLayout navBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        android.util.Log.d("PreguntaEspecial", "onCreate started");
        startMusic();
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                    this::handleBack
            );
        }
        ui = new UiKit(this);
        ui.setTheme(progress().getBoolean(KEY_THEME_LILAC, false));
        android.util.Log.d("PreguntaEspecial", "UI and Theme set");
        
        // Ensure the relationship date is set to July 19, 2026 as requested
        Calendar c = Calendar.getInstance();
        c.set(2026, Calendar.JULY, 19, 0, 0, 0);
        c.set(Calendar.MILLISECOND, 0);
        progress().edit().putLong(KEY_START_AT, c.getTimeInMillis()).apply();
        android.util.Log.d("PreguntaEspecial", "Date set");

        if (shouldShowBirthdayGate()) {
            android.util.Log.d("PreguntaEspecial", "Showing Birthday Gate");
            showBirthdayGate();
        } else if (progress().getBoolean(KEY_YES_ANSWERED, false)) {
            android.util.Log.d("PreguntaEspecial", "Showing App Shell");
            fetchRealWeather(); // Start weather fetch
            showAppShell();
        } else if (progress().getBoolean(KEY_FINAL_UNLOCKED, false)) {
            android.util.Log.d("PreguntaEspecial", "Showing Question");
            showQuestion();
        } else {
            android.util.Log.d("PreguntaEspecial", "Showing Intro");
            showIntro();
        }
        android.util.Log.d("PreguntaEspecial", "onCreate finished");
    }

    private void fetchRealWeather() {
        new Thread(() -> {
            try {
                android.util.Log.d("PreguntaEspecial", "Fetching location via IP...");
                // 1. Get Location via IP
                URL ipUrl = new URL("https://ipapi.co/json/");
                HttpURLConnection ipConn = (HttpURLConnection) ipUrl.openConnection();
                ipConn.setRequestMethod("GET");
                ipConn.setConnectTimeout(8000);
                ipConn.setReadTimeout(8000);
                ipConn.setRequestProperty("User-Agent", "Mozilla/5.0");
                
                BufferedReader reader = new BufferedReader(new InputStreamReader(ipConn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();
                
                JSONObject ipJson = new JSONObject(sb.toString());
                double lat = ipJson.optDouble("latitude", 0);
                double lon = ipJson.optDouble("longitude", 0);
                String city = ipJson.optString("city", "tu ubicación");
                android.util.Log.d("PreguntaEspecial", "Location found: " + city + " (" + lat + ", " + lon + ")");
                
                if (lat != 0 || lon != 0) {
                    // 2. Get Weather via Open-Meteo
                    URL wUrl = new URL("https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon + "&current_weather=true");
                    HttpURLConnection wConn = (HttpURLConnection) wUrl.openConnection();
                    wConn.setRequestMethod("GET");
                    wConn.setConnectTimeout(8000);
                    
                    reader = new BufferedReader(new InputStreamReader(wConn.getInputStream()));
                    sb = new StringBuilder();
                    while ((line = reader.readLine()) != null) sb.append(line);
                    reader.close();
                    
                    JSONObject wJson = new JSONObject(sb.toString());
                    JSONObject current = wJson.optJSONObject("current_weather");
                    if (current != null) {
                        realWmoCode = current.optInt("weathercode", -1);
                        realIsDay = current.optInt("is_day", 1) == 1;
                        android.util.Log.d("PreguntaEspecial", "Weather updated: Code=" + realWmoCode + " Day=" + realIsDay);
                        
                        runOnUiThread(() -> {
                            if (activeGardenView != null) {
                                activeGardenView.setRealWeather(realWmoCode, realIsDay);
                            }
                        });
                    }
                }
            } catch (Exception e) {
                android.util.Log.e("PreguntaEspecial", "Weather fetch failed: " + e.getMessage());
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        photoLoader.shutdownNow();
        photoSaver.shutdownNow();
        synchronized (this) {
            if (tone != null) {
                tone.release();
                tone = null;
            }
        }
        if (backgroundMusic != null) {
            backgroundMusic.stop();
            backgroundMusic.release();
        }
        super.onDestroy();
    }

    private void startMusic() {
        // Placeholder for background music logic
        // If the user adds a lofi.mp3 to raw folder:
        // backgroundMusic = MediaPlayer.create(this, R.raw.lofi);
        // backgroundMusic.setLooping(true);
        // backgroundMusic.start();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PICK_PHOTO && resultCode == RESULT_OK && data != null && data.getData() != null) {
            promptMemoryNote(data.getData());
        }
    }

    @Override
    @SuppressLint("GestureBackNavigation")
    public void onBackPressed() {
        handleBack();
    }

    private void handleBack() {
        if (!tabSubHistory.isEmpty()) {
            LinearLayout prev = tabSubHistory.remove(tabSubHistory.size() - 1);
            setScene(prev, false);
            return;
        }
        if (!screenHistory.isEmpty()) {
            currentScreen = screenHistory.remove(screenHistory.size() - 1);
            setContentView(currentScreen);
            return;
        }
        if (activeTab != TAB_HOME && activeTab != -1) {
            switchTab(TAB_HOME);
            return;
        }
        finish();
    }

    private void showIntro() {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setPadding(dp(28), dp(32), dp(28), dp(32));
        hero.setBackground(ui.glassCard(32));
        hero.setElevation(dp(8));
        content.addView(hero, matchWrap());

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.FROG);
        mascot.setOnClickListener(v -> tapSecret());
        hero.addView(mascot, matchWrap());

        TextView title = text("Para ti", 34, true, ui.getAccent());
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = matchWrap();
        titleParams.setMargins(0, dp(12), 0, 0);
        hero.addView(title, titleParams);

        TextView subtitle = text("Un mini juego bonito.", 18, false, INK);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setLineSpacing(dp(4), 1.0f);
        LinearLayout.LayoutParams subtitleParams = matchWrap();
        subtitleParams.setMargins(dp(4), dp(10), dp(4), dp(16));
        hero.addView(subtitle, subtitleParams);

        hero.addView(introPanel());

        Button start = primaryButton("Empezar");
        start.setOnClickListener(v -> showCards());
        hero.addView(start, wideButtonParams());

        setScene(content);
    }

    private void showCards() {
        activeStep = MissionStep.CARDS;
        openedCards = 0;
        LinearLayout content = baseContent();
        content.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);

        missionHeader(content, "", "Tarjetas", "Abre las 4.");

        for (int i = 0; i < Content.CARD_TITLES.length; i++) {
            LinearLayout card = clueCard(i);
            LinearLayout.LayoutParams cardParams = matchWrap();
            cardParams.setMargins(0, dp(6), 0, dp(8));
            content.addView(card, cardParams);
        }

        sealedButton = secondaryButton("Cerrado");
        sealedButton.setEnabled(false);
        sealedButton.setAlpha(0.6f);
        sealedButton.setOnClickListener(v -> showReward("Bien hecho", "Siguiente: memoria", this::showMemoryGame));
        content.addView(sealedButton, wideButtonParams());

        setScene(content);
    }

    private LinearLayout clueCard(int index) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(22), dp(22), dp(22), dp(22));
        card.setMinimumHeight(dp(110));
        card.setElevation(dp(6));
        card.setBackground(ui.glassCard(28));
        card.setClickable(true);
        card.setFocusable(true);

        TextView badge = pill(index == 3 ? "pista" : "cerrada", index == 3 ? TEAL : ui.getAccent());
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeParams.gravity = Gravity.END;
        card.addView(badge, badgeParams);

        TextView title = text("Tarjeta " + (index + 1), 22, true, INK);
        card.addView(title, matchWrap());

        TextView body = text("Toca para abrir", 16, false, TEAL);
        LinearLayout.LayoutParams bodyParams = matchWrap();
        bodyParams.topMargin = dp(10);
        card.addView(body, bodyParams);

        card.setOnClickListener(v -> {
            if (card.getTag() != null) return;
            card.setTag("open");
            openedCards++;
            feedback(false);
            badge.setText("abierta");
            title.setText(Content.CARD_TITLES[index]);
            body.setText(Content.CARD_MESSAGES[index]);
            body.setTextColor(INK);
            Animations.pop(card);

            if (openedCards == 4 && sealedButton != null) {
                sealedButton.setText("Continuar ✨");
                sealedButton.setEnabled(true);
                sealedButton.setAlpha(1f);
                feedback(true);
                Animations.pop(sealedButton);
            }
        });
        return card;
    }

    private void showMemoryGame() {
        activeStep = MissionStep.MEMORY;
        firstMemoryIndex = -1;
        matchedPairs = 0;
        String[] values = MemoryDeck.shuffled(random);
        System.arraycopy(values, 0, memoryValues, 0, values.length);

        LinearLayout content = baseContent();
        content.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        missionHeader(content, "", "Memoria", "Haz 3 pares.");

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        grid.setUseDefaultMargins(true);
        grid.setPadding(dp(8), dp(8), dp(8), dp(8));
        for (int i = 0; i < memoryTiles.length; i++) {
            TextView tile = text("?", 28, true, ROSE);
            tile.setGravity(Gravity.CENTER);
            tile.setBackground(ui.glassCard(32));
            tile.setElevation(dp(4));
            tile.setClickable(true);
            tile.setTag("hidden");
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = dp(120);
            lp.height = dp(96);
            lp.setMargins(dp(8), dp(8), dp(8), dp(8));
            grid.addView(tile, lp);
            final int index = i;
            memoryTiles[i] = tile;
            tile.setOnClickListener(v -> revealMemory(index));
        }
        content.addView(grid);

        memoryStatus = text("Pares: 0/3", 18, true, TEAL);
        memoryStatus.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = matchWrap();
        statusParams.setMargins(0, dp(12), 0, dp(6));
        content.addView(memoryStatus, statusParams);

        Button next = secondaryButton("Cerrado");
        next.setEnabled(false);
        next.setAlpha(0.6f);
        next.setOnClickListener(v -> showReward("Muy bien", "Siguiente: ruleta", this::showWheel));
        sealedButton = next;
        content.addView(next, wideButtonParams());

        setScene(content);
    }

    private void revealMemory(int index) {
        TextView tile = memoryTiles[index];
        if (!"hidden".equals(tile.getTag())) return;

        tile.setText(memoryValues[index]);
        tile.setTag("shown");
        tile.setTextColor(Color.WHITE);
        tile.setBackground(ui.gradientRound(TEAL, Color.rgb(40, 140, 145), 0, 0, 20));
        feedback(false);
        Animations.pop(tile);

        if (firstMemoryIndex == -1) {
            firstMemoryIndex = index;
            return;
        }

        int first = firstMemoryIndex;
        firstMemoryIndex = -1;
        if (memoryValues[first].equals(memoryValues[index])) {
            memoryTiles[first].setTag("matched");
            tile.setTag("matched");
            matchedPairs++;
            if (memoryStatus != null) memoryStatus.setText("Pares: " + matchedPairs + "/3");
            feedback(true);
            if (matchedPairs == 3 && sealedButton != null) {
                sealedButton.setText("Ruleta");
                sealedButton.setEnabled(true);
                sealedButton.setAlpha(1f);
                Animations.pop(sealedButton);
            }
        } else {
            tile.postDelayed(() -> {
                hideMemory(first);
                hideMemory(index);
            }, 650);
        }
    }

    private void hideMemory(int index) {
        TextView tile = memoryTiles[index];
        if (!"shown".equals(tile.getTag())) return;
        tile.setText("?");
        tile.setTag("hidden");
        tile.setTextColor(ROSE);
        tile.setBackground(ui.gradientRound(Color.WHITE, Color.rgb(255, 248, 250), 0, 0, 20));
    }

    private void showWheel() {
        activeStep = MissionStep.WHEEL;
        wheelSpins = 0;
        LinearLayout content = baseContent();
        content.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        missionHeader(content, "", "Ruleta", "Gira 5 veces.");

        wheelView = new DoodleWheelView(this);
        content.addView(wheelView, matchWrap());

        wheelReason = text("Toca girar", 26, true, INK);
        wheelReason.setGravity(Gravity.CENTER);
        wheelReason.setMinHeight(dp(80));
        wheelReason.setPadding(dp(20), dp(16), dp(20), dp(16));
        wheelReason.setBackground(ui.glassCard(28));
        wheelReason.setElevation(dp(8));
        LinearLayout.LayoutParams reasonParams = matchWrap();
        reasonParams.setMargins(0, dp(12), 0, dp(12));
        content.addView(wheelReason, reasonParams);

        Button spin = primaryButton("Girar");
        spin.setOnClickListener(v -> spinWheel(spin));
        content.addView(spin, wideButtonParams());

        wheelStatus = text("Giros: 0/5", 18, true, TEAL);
        wheelStatus.setGravity(Gravity.CENTER);
        content.addView(wheelStatus, matchWrap());

        wheelNextButton = secondaryButton("Cerrado");
        wheelNextButton.setEnabled(false);
        wheelNextButton.setAlpha(0.6f);
        wheelNextButton.setOnClickListener(v -> showReward("Listo", "Siguiente: luces", this::showConstellation));
        content.addView(wheelNextButton, wideButtonParams());

        setScene(content);
    }

    private void spinWheel(Button spin) {
        wheelSpins++;
        String reason = Content.WHEEL_REASONS[random.nextInt(Content.WHEEL_REASONS.length)];
        wheelReason.setText(reason);
        feedback(false);
        Animations.pop(wheelReason);
        if (wheelView != null) wheelView.spin();
        spin.animate().rotationBy(360).setDuration(500).start();
        if (wheelStatus != null) wheelStatus.setText("Giros: " + Math.min(wheelSpins, 5) + "/5");
        if (wheelSpins >= 5 && wheelNextButton != null) {
            wheelNextButton.setText("Continuar");
            wheelNextButton.setEnabled(true);
            wheelNextButton.setAlpha(1f);
            feedback(true);
            Animations.pop(wheelNextButton);
        }
    }

    private void showConstellation() {
        activeStep = MissionStep.LIGHTS;
        foundLights = 0;
        LinearLayout content = baseContent();
        content.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        missionHeader(content, "", "Luces", "Encuentra 5.");

        FrameLayout sky = new FrameLayout(this);
        sky.setBackground(ui.gradientRound(Color.rgb(15, 20, 45), Color.rgb(35, 45, 90), 0, 0, 28));
        sky.setElevation(dp(8));
        LinearLayout.LayoutParams skyParams = matchWrap();
        skyParams.height = dp(280);
        skyParams.setMargins(0, dp(10), 0, dp(12));
        content.addView(sky, skyParams);

        int[][] positions = {{16, 24}, {72, 18}, {48, 43}, {23, 67}, {78, 75}};
        for (int i = 0; i < positions.length; i++) {
            TextView light = text("*", 32, true, GOLD);
            light.setGravity(Gravity.CENTER);
            light.setBackground(ui.gradientRound(Color.argb(80, 255, 255, 255), Color.argb(40, 255, 230, 180), 0, 0, 30));
            light.setElevation(dp(4));
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(60), dp(60));
            lp.leftMargin = percent(dp(250), positions[i][0]);
            lp.topMargin = percent(dp(300), positions[i][1]);
            sky.addView(light, lp);
            final int index = i;
            light.setOnClickListener(v -> collectLight(light, index));
        }

        lightStatus = text("Luces: 0/5", 18, true, TEAL);
        lightStatus.setGravity(Gravity.CENTER);
        content.addView(lightStatus, matchWrap());

        sealedButton = secondaryButton("Cerrado");
        sealedButton.setEnabled(false);
        sealedButton.setAlpha(0.6f);
        sealedButton.setOnClickListener(v -> showReward("Brillaste", "Siguiente: candado", this::showLock));
        content.addView(sealedButton, wideButtonParams());

        setScene(content);
    }

    private void collectLight(TextView light, int index) {
        if (light.getTag() != null) return;
        light.setTag("found");
        foundLights++;
        light.setText("si");
        light.setTextSize(17);
        light.setTextColor(Color.WHITE);
        light.setBackground(ui.gradientRound(ROSE, CORAL, 0, 0, 30));
        feedback(false);
        Animations.pop(light);

        if (lightStatus != null) {
            lightStatus.setText(Content.LIGHT_MESSAGES[index] + "  -  " + foundLights + "/5");
        }
        if (foundLights == 5 && sealedButton != null) {
            sealedButton.setText("Continuar");
            sealedButton.setEnabled(true);
            sealedButton.setAlpha(1f);
            feedback(true);
            Animations.pop(sealedButton);
        }
    }

    private void showLock() {
        activeStep = MissionStep.LOCK;
        lockInput = "";
        LinearLayout content = baseContent();
        content.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        missionHeader(content, "", "Candado", "Código: pistas.");

        lockDisplay = text("_ _ _", 42, true, ROSE);
        lockDisplay.setGravity(Gravity.CENTER);
        lockDisplay.setPadding(dp(20), dp(20), dp(20), dp(20));
        lockDisplay.setBackground(ui.glassCard(28));
        lockDisplay.setElevation(dp(8));
        LinearLayout.LayoutParams displayParams = matchWrap();
        displayParams.setMargins(0, dp(12), 0, dp(16));
        content.addView(lockDisplay, displayParams);

        GridLayout keypad = new GridLayout(this);
        keypad.setColumnCount(3);
        keypad.setPadding(dp(12), dp(12), dp(12), dp(12));
        keypad.setBackground(ui.glassCard(24));
        keypad.setElevation(dp(6));
        for (int i = 1; i <= 9; i++) addKey(keypad, String.valueOf(i));
        addKey(keypad, "borrar");
        addKey(keypad, "0");
        addKey(keypad, "ok");
        content.addView(keypad);
        setScene(content);
    }

    private void addKey(GridLayout keypad, String label) {
        Button key = "ok".equals(label) ? primaryButton(label) : secondaryButton(label);
        key.setTextSize("borrar".equals(label) ? 14 : 18);
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = dp(80);
        lp.height = dp(52);
        lp.setMargins(dp(5), dp(5), dp(5), dp(5));
        keypad.addView(key, lp);
        key.setOnClickListener(v -> pressKey(label));
    }

    private void pressKey(String label) {
        if ("borrar".equals(label)) {
            if (lockInput.length() > 0) lockInput = lockInput.substring(0, lockInput.length() - 1);
        } else if ("ok".equals(label)) {
            if (LockCode.isValid(lockInput)) {
                showLetter();
                return;
            }
            lockInput = "";
            if (lockDisplay != null) {
                lockDisplay.setText("código incorrecto");
                Animations.shake(lockDisplay);
                lockDisplay.postDelayed(this::updateLockDisplay, 700);
            }
            return;
        } else if (lockInput.length() < 3) {
            lockInput += label;
        }
        updateLockDisplay();
    }

    private void updateLockDisplay() {
        if (lockDisplay == null) return;
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            if (i > 0) builder.append(" ");
            builder.append(i < lockInput.length() ? lockInput.charAt(i) : "_");
        }
        lockDisplay.setText(builder.toString());
    }

    private void showBirthdayGate() {
        lockInput = "";
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(24), dp(28), dp(24), dp(28));
        panel.setBackground(ui.glassCard(32));
        panel.setElevation(dp(8));
        content.addView(panel, matchWrap());

        panel.addView(new BirthdayFireworksView(this), matchWrap());

        TextView title = text("Feliz cumpleaños, mi niña bonita", 30, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        DoodleMascotView frog = new DoodleMascotView(this, DoodleMascotView.FROG);
        panel.addView(frog, matchWrap());

        TextView body = text(birthdayMessage(), 19, true, INK);
        body.setGravity(Gravity.CENTER);
        body.setPadding(dp(20), dp(20), dp(20), dp(20));
        body.setBackground(ui.glassCard(24));
        LinearLayout.LayoutParams bodyParams = matchWrap();
        bodyParams.setMargins(0, dp(14), 0, dp(14));
        panel.addView(body, bodyParams);

        TextView hint = text("Código para abrir la sorpresa", 15, true, TEAL);
        hint.setGravity(Gravity.CENTER);
        panel.addView(hint, matchWrap());

        lockDisplay = text("_ _ _", 32, true, ROSE);
        lockDisplay.setGravity(Gravity.CENTER);
        lockDisplay.setPadding(dp(16), dp(14), dp(16), dp(14));
        lockDisplay.setBackground(ui.glassCard(24));
        LinearLayout.LayoutParams displayParams = matchWrap();
        displayParams.setMargins(0, dp(12), 0, dp(12));
        panel.addView(lockDisplay, displayParams);

        GridLayout keypad = new GridLayout(this);
        keypad.setColumnCount(3);
        keypad.setPadding(dp(8), dp(8), dp(8), dp(8));
        keypad.setBackground(ui.glassCard(24));
        for (int i = 1; i <= 9; i++) addBirthdayKey(keypad, String.valueOf(i));
        addBirthdayKey(keypad, "borrar");
        addBirthdayKey(keypad, "0");
        addBirthdayKey(keypad, "ok");
        panel.addView(keypad);

        setScene(content);
    }

    private String birthdayMessage() {
        return "Hoy el día empieza con fuegos artificiales para ti.\n\n"
                + "Feliz cumpleaños, mi niña bonita. Ya un año más, y de corazón espero que este día te la pases muy bien, que sonrías mucho y que seas muy feliz hoy y siempre.\n\n"
                + "Te deseo lo mejor, porque te mereces cosas bonitas, calma, alegría y mucho amor. Gracias por todo lo que eres y por todo lo que haces sentir.\n\n"
                + "Te mando un fuerte abrazo. Sabes que cuentas conmigo para todo, en los días bonitos y también en los difíciles.\n\n"
                + "Te amooo. De nuevo: feliz cumpleaños.";
    }

    private void addBirthdayKey(GridLayout keypad, String label) {
        Button key = "ok".equals(label) ? primaryButton(label) : secondaryButton(label);
        key.setTextSize("borrar".equals(label) ? 14 : 16);
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = dp(78);
        lp.height = dp(48);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        keypad.addView(key, lp);
        key.setOnClickListener(v -> pressBirthdayKey(label));
    }

    private void pressBirthdayKey(String label) {
        if ("borrar".equals(label)) {
            if (lockInput.length() > 0) lockInput = lockInput.substring(0, lockInput.length() - 1);
        } else if ("ok".equals(label)) {
            if (LockCode.isValid(lockInput)) {
                progress().edit()
                        .putInt(KEY_BIRTHDAY_UNLOCKED_DAY, daysSince(0))
                        .putBoolean(KEY_BIRTHDAY_GATE_DONE, true)
                        .putBoolean(KEY_FINAL_UNLOCKED, false)
                        .putBoolean(KEY_YES_ANSWERED, false)
                        .remove(KEY_YES_AT)
                        .apply();
                feedback(true);
                showIntro();
                return;
            }
            lockInput = "";
            if (lockDisplay != null) {
                lockDisplay.setText("código incorrecto");
                Animations.shake(lockDisplay);
                lockDisplay.postDelayed(this::updateLockDisplay, 700);
            }
            return;
        } else if (lockInput.length() < 3) {
            lockInput += label;
        }
        updateLockDisplay();
    }

    private void showLetter() {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        activeStep = MissionStep.LOCK;
        missionHeader(content, "Final", "Mensaje", "Para ti.");

        String[] letterBubbles = Content.LETTER.split("\\n\\n");
        for (String line : letterBubbles) {
            TextView bubble = text(line, 21, true, INK);
            bubble.setGravity(Gravity.CENTER);
            bubble.setLineSpacing(dp(5), 1.0f);
            bubble.setPadding(dp(24), dp(24), dp(24), dp(24));
            bubble.setBackground(ui.glassCard(28));
            bubble.setElevation(dp(4));
            LinearLayout.LayoutParams bubbleParams = matchWrap();
            bubbleParams.setMargins(0, dp(12), 0, dp(12));
            content.addView(bubble, bubbleParams);
        }

        LinearLayout promises = new LinearLayout(this);
        promises.setOrientation(LinearLayout.VERTICAL);
        promises.setPadding(dp(20), dp(16), dp(20), dp(16));
        promises.setBackground(ui.gradientRound(Color.rgb(250, 255, 253), Color.WHITE, 0, 0, 24));
        promises.setElevation(dp(4));
        String[] smallPromises = {
                "Cuidarte bonito.",
                "Escucharte bien.",
                "Elegirte con hechos."
        };
        for (String promise : smallPromises) {
            TextView row = text(promise, 17, false, INK);
            row.setPadding(0, dp(6), 0, dp(6));
            promises.addView(row, matchWrap());
        }
        LinearLayout.LayoutParams promiseParams = matchWrap();
        promiseParams.setMargins(0, 0, 0, dp(20));
        content.addView(promises, promiseParams);

        Button next = primaryButton("Siguiente");
        next.setOnClickListener(v -> showQuestion());
        content.addView(next, wideButtonParams());
        setScene(content);
    }

    private void showQuestion() {
        progress().edit().putBoolean(KEY_FINAL_UNLOCKED, true).apply();
        FrameLayout frame = baseFrame();
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(20), dp(24), dp(20), dp(24));
        frame.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(28), dp(32), dp(28), dp(32));
        panel.setBackground(ui.glassCard(32));
        panel.setElevation(dp(12));
        content.addView(panel, matchWrap());

        TextView eyebrow = pill("pregunta final", TEAL);
        LinearLayout.LayoutParams eyebrowParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        eyebrowParams.gravity = Gravity.CENTER_HORIZONTAL;
        eyebrowParams.setMargins(0, 0, 0, dp(20));
        panel.addView(eyebrow, eyebrowParams);

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.FROG);
        mascot.setOnClickListener(v -> tapSecret());
        panel.addView(mascot, matchWrap());

        TextView title = text(Content.QUESTION_TITLE, 34, true, ROSE);
        title.setGravity(Gravity.CENTER);
        title.setLineSpacing(dp(4), 1.0f);
        LinearLayout.LayoutParams titleParams = matchWrap();
        titleParams.setMargins(0, dp(12), 0, 0);
        panel.addView(title, titleParams);

        TextView subtitle = text(Content.QUESTION_SUBTITLE, 19, false, INK);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setLineSpacing(dp(5), 1.0f);
        LinearLayout.LayoutParams subtitleParams = matchWrap();
        subtitleParams.setMargins(dp(2), dp(24), dp(2), dp(28));
        panel.addView(subtitle, subtitleParams);

        TextView promise = text("De verdad y bonito.", 17, true, TEAL);
        promise.setGravity(Gravity.CENTER);
        promise.setPadding(dp(18), dp(14), dp(18), dp(14));
        promise.setBackground(ui.glassCard(20));
        LinearLayout.LayoutParams promiseParams = matchWrap();
        promiseParams.setMargins(0, 0, 0, dp(32));
        panel.addView(promise, promiseParams);

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        panel.addView(actions, matchWrap());

        Button yes = primaryButton("SÍ, QUIERO ✨");
        yes.setOnClickListener(v -> {
            feedback(true);
            progress().edit()
                    .putBoolean(KEY_YES_ANSWERED, true)
                    .putLong(KEY_YES_AT, System.currentTimeMillis())
                    .putLong(KEY_START_AT, System.currentTimeMillis())
                    .apply();
            showYes();
        });
        actions.addView(yes, buttonParams());

        noButton = secondaryButton("Aún no");
        noButton.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.performClick();
                moveNoButton();
            }
            return true;
        });
        noButton.setOnClickListener(v -> moveNoButton());
        actions.addView(noButton, buttonParams());
        showFrame(frame);
    }

    private void showYes() {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(20), dp(22), dp(20), dp(20));
        panel.setBackground(ui.gradientRound(Color.WHITE, Color.rgb(245, 255, 253), 0, 0, 32));
        panel.setElevation(dp(10));
        content.addView(panel, matchWrap());

        TextView badge = pill("respuesta guardada", ROSE);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeParams.gravity = Gravity.CENTER_HORIZONTAL;
        badgeParams.setMargins(0, 0, 0, dp(14));
        panel.addView(badge, badgeParams);

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.FROG);
        mascot.setOnClickListener(v -> tapSecret());
        panel.addView(mascot, matchWrap());

        DoodleMascotView hearts = new DoodleMascotView(this, DoodleMascotView.HEARTS);
        panel.addView(hearts, matchWrap());

        TextView title = text(Content.YES_TITLE, 30, true, TEAL);
        title.setGravity(Gravity.CENTER);
        title.setLineSpacing(dp(4), 1.0f);
        panel.addView(title, matchWrap());

        TextView body = text(Content.YES_MESSAGE, 19, false, INK);
        body.setGravity(Gravity.CENTER);
        body.setLineSpacing(dp(6), 1.0f);
        body.setPadding(dp(16), dp(16), dp(16), dp(16));
        body.setBackground(ui.gradientRound(Color.rgb(250, 255, 253), Color.WHITE, 0, 0, 20));
        LinearLayout.LayoutParams bodyParams = matchWrap();
        bodyParams.setMargins(0, dp(20), 0, 0);
        panel.addView(body, bodyParams);

        TextView closing = text("Cuidarnos bonito.", 17, true, ROSE);
        closing.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams closingParams = matchWrap();
        closingParams.setMargins(0, dp(18), 0, 0);
        panel.addView(closing, closingParams);

        Button startApp = primaryButton("Entrar a nuestro rinconcito ✨");
        startApp.setOnClickListener(v -> showAppShell());
        panel.addView(startApp, wideButtonParams());

        Button replay = secondaryButton("Ver pregunta");
        replay.setOnClickListener(v -> showAnsweredQuestion());
        panel.addView(replay, wideButtonParams());
        setScene(content);
    }

    private void showTogetherHome() {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        long yesAt = startAt();
        int days = daysSince(yesAt);

        // Header Card (Status)
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER_HORIZONTAL);
        header.setPadding(dp(22), dp(24), dp(22), dp(24));
        header.setBackground(ui.glassCard(32));
        header.setElevation(dp(8));
        content.addView(header, matchWrap());

        TextView partnerTitle = text(partnerName(), 36, true, ROSE);
        partnerTitle.setGravity(Gravity.CENTER);
        header.addView(partnerTitle, matchWrap());

        TextView counterBadge = pill(relationshipCounter(yesAt), TEAL);
        LinearLayout.LayoutParams counterParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        counterParams.topMargin = dp(8);
        counterParams.gravity = Gravity.CENTER_HORIZONTAL;
        header.addView(counterBadge, counterParams);

        TextView daily = text(dailyPhrase(days), 18, true, INK);
        daily.setGravity(Gravity.CENTER);
        daily.setAlpha(0.85f);
        LinearLayout.LayoutParams dailyParams = matchWrap();
        dailyParams.topMargin = dp(12);
        header.addView(daily, dailyParams);

        if (isAnniversaryDay()) {
            Button anniv = primaryButton("Nuestra fecha especial ✨");
            anniv.setOnClickListener(v -> showAnniversarySurprise());
            LinearLayout.LayoutParams annivParams = wideButtonParams();
            annivParams.topMargin = dp(16);
            header.addView(anniv, annivParams);
        }

        // Window Frame Container
        FrameLayout windowContainer = new FrameLayout(this);
        windowContainer.setBackground(ui.windowFrame(32));
        windowContainer.setElevation(dp(10));
        LinearLayout.LayoutParams windowParams = matchWrap();
        windowParams.topMargin = dp(20);
        windowParams.gravity = Gravity.CENTER_HORIZONTAL;
        content.addView(windowContainer, windowParams);

        // Garden View
        activeGardenView = new DoodleGardenView(this);
        activeGardenView.setLilacTheme(progress().getBoolean(KEY_THEME_LILAC, false));
        activeGardenView.setGrowthDays(gardenGrowthDays(), false);
        activeGardenView.setPreviewMode(true);
        activeGardenView.setNight(isNightTime());
        activeGardenView.setDry(isGardenDry());
        
        if (realWmoCode != -1) {
            activeGardenView.setRealWeather(realWmoCode, realIsDay);
        }
        
        FrameLayout.LayoutParams gardenParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(175));
        int margin = dp(8);
        gardenParams.setMargins(margin, margin, margin, margin);
        windowContainer.addView(activeGardenView, gardenParams);

        // Window Panes (Cross effect)
        View vBar = new View(this);
        vBar.setBackgroundColor(Color.argb(70, 255, 255, 255));
        FrameLayout.LayoutParams vBarLP = new FrameLayout.LayoutParams(dp(4), ViewGroup.LayoutParams.MATCH_PARENT);
        vBarLP.gravity = Gravity.CENTER_HORIZONTAL;
        vBarLP.setMargins(0, margin, 0, margin);
        windowContainer.addView(vBar, vBarLP);

        View hBar = new View(this);
        hBar.setBackgroundColor(Color.argb(70, 255, 255, 255));
        FrameLayout.LayoutParams hBarLP = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(4));
        hBarLP.gravity = Gravity.CENTER_VERTICAL;
        hBarLP.setMargins(margin, 0, margin, 0);
        windowContainer.addView(hBar, hBarLP);

        TextView gardenStatus = text(isNightTime() ? "El jardín descansa bajo la luna." : "El jardín brilla con el sol.", 14, true, TEAL);
        gardenStatus.setGravity(Gravity.CENTER);
        gardenStatus.setPadding(0, dp(12), 0, 0);
        content.addView(gardenStatus, matchWrap());

        // Quick Actions Row
        LinearLayout actions = menuRow();
        actions.setPadding(0, dp(16), 0, dp(16));
        content.addView(actions, matchWrap());

        Button water = primaryButton("Regar Jardín 💧");
        water.setOnClickListener(v -> waterGarden());
        actions.addView(water, buttonParams());

        Button note = primaryButton("Notita Hoy ✉️");
        note.setOnClickListener(v -> showDailyNote(days));
        actions.addView(note, buttonParams());

        // Extras Section (Modern List)
        TextView extrasTitle = text("Más detalles", 20, true, INK);
        extrasTitle.setPadding(dp(4), dp(8), 0, dp(12));
        content.addView(extrasTitle, matchWrap());

        content.addView(extraItem("Citas Aleatorias", "✨ Ideas para nosotros", () -> showDates()));
        content.addView(extraItem("Logros y Progreso", "🏆 Nuestro camino", () -> showAchievements()));
        content.addView(extraItem("Para un mal día", "🧸 Apoyo y cariño", () -> showBadDay(days)));
        content.addView(extraItem("Minijuegos", "🎮 Volver a jugar", () -> showCards()));

        setScene(content);
    }

    private LinearLayout extraItem(String title, String subtitle, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setGravity(Gravity.CENTER_HORIZONTAL); // Centrar contenido de los extras también
        row.setPadding(dp(20), dp(16), dp(20), dp(16));
        row.setBackground(ui.glassCard(24));
        row.setClickable(true);
        row.setFocusable(true);
        LinearLayout.LayoutParams lp = matchWrap();
        lp.setMargins(0, 0, 0, dp(10));
        row.setLayoutParams(lp);
        
        TextView t = text(title, 17, true, INK);
        t.setGravity(Gravity.CENTER);
        row.addView(t, matchWrap());
        
        TextView s = text(subtitle, 13, false, TEAL);
        s.setGravity(Gravity.CENTER);
        row.addView(s, matchWrap());
        
        row.setOnClickListener(v -> action.run());
        return row;
    }

    private void showLovePop() {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(24), dp(28), dp(24), dp(28));
        panel.setBackground(ui.gradientRound(Color.WHITE, Color.rgb(255, 245, 248), 0, 0, 32));
        panel.setElevation(dp(6));
        content.addView(panel, matchWrap());

        DoodleMascotView hearts = new DoodleMascotView(this, DoodleMascotView.HEARTS);
        panel.addView(hearts, matchWrap());

        TextView title = text("Yo también te quiero", 30, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        TextView body = text("Hoy también te elegiría.", 19, true, INK);
        body.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams bodyParams = matchWrap();
        bodyParams.setMargins(0, dp(16), 0, dp(12));
        panel.addView(body, bodyParams);

        Button back = primaryButton("Volver");
        back.setOnClickListener(v -> showTogetherHome());
        panel.addView(back, wideButtonParams());

        setScene(content);
        feedback(true);
    }

    private void showSimpleDoodle(String titleText, String bodyText, int mascotType) {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = mainPanel(Color.rgb(255, 248, 245), ROSE);
        content.addView(panel, matchWrap());

        DoodleMascotView mascot = new DoodleMascotView(this, mascotType);
        panel.addView(mascot, matchWrap());

        TextView title = text(titleText, 30, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        TextView body = text(bodyText, 19, true, INK);
        body.setGravity(Gravity.CENTER);
        body.setLineSpacing(dp(6), 1.0f);
        body.setPadding(dp(14), dp(14), dp(14), dp(14));
        body.setBackground(ui.gradientRound(Color.rgb(255, 253, 248), Color.rgb(255, 245, 240), 0, 0, 24));
        LinearLayout.LayoutParams bodyParams = matchWrap();
        bodyParams.setMargins(0, dp(18), 0, dp(12));
        panel.addView(body, bodyParams);

        Button back = primaryButton("Volver");
        back.setOnClickListener(v -> showTogetherHome());
        panel.addView(back, wideButtonParams());
        setScene(content);
        feedback(true);
    }

    private void showListScreen(String titleText, String[] items, int mascotType) {
        showListScreen(titleText, items, mascotType, null, null, null);
    }

    private void showListScreen(String titleText, String[] items, int mascotType, String footerText, String actionText, Runnable action) {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(20), dp(22), dp(20), dp(20));
        panel.setBackground(ui.glassCard(32));
        panel.setElevation(dp(8));
        content.addView(panel, matchWrap());

        DoodleMascotView mascot = new DoodleMascotView(this, mascotType);
        panel.addView(mascot, matchWrap());

        TextView title = text(titleText, 30, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        for (String item : items) {
            TextView row = text("  " + item, 17, true, INK);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(14), dp(11), dp(14), dp(11));
            row.setBackground(ui.glassCard(20));
            LinearLayout.LayoutParams rowParams = matchWrap();
            rowParams.setMargins(0, dp(6), 0, dp(4));
            panel.addView(row, rowParams);
        }

        if (footerText != null) {
            TextView footer = text(footerText, 16, true, TEAL);
            footer.setGravity(Gravity.CENTER);
            footer.setLineSpacing(dp(5), 1.0f);
            LinearLayout.LayoutParams footerParams = matchWrap();
            footerParams.setMargins(0, dp(10), 0, 0);
            panel.addView(footer, footerParams);
        }

        if (actionText != null && action != null) {
            Button actionButton = primaryButton(actionText);
            actionButton.setOnClickListener(v -> action.run());
            panel.addView(actionButton, wideButtonParams());
        }

        Button back = primaryButton("Volver");
        back.setOnClickListener(v -> showTogetherHome());
        panel.addView(back, wideButtonParams());
        setScene(content);
    }

    private void showDates() {
        showRandomDate(Content.DATE_IDEAS[random.nextInt(Content.DATE_IDEAS.length)]);
    }

    private void showRandomDate(String idea) {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = mainPanel(Color.rgb(245, 255, 245), TEAL);
        content.addView(panel, matchWrap());

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.FLOWERS);
        panel.addView(mascot, matchWrap());

        TextView title = text("Cita aleatoria", 30, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        TextView result = text(idea, 22, true, INK);
        result.setGravity(Gravity.CENTER);
        result.setPadding(dp(16), dp(18), dp(16), dp(18));
        result.setBackground(ui.gradientRound(Color.rgb(255, 252, 245), Color.rgb(240, 255, 240), 0, 0, 24));
        LinearLayout.LayoutParams resultParams = matchWrap();
        resultParams.setMargins(0, dp(12), 0, dp(4));
        panel.addView(result, resultParams);

        Button randomDate = primaryButton("Aleatorio");
        randomDate.setOnClickListener(v -> showDates());
        panel.addView(randomDate, wideButtonParams());

        Button back = secondaryButton("Volver");
        back.setOnClickListener(v -> showTogetherHome());
        panel.addView(back, wideButtonParams());

        setScene(content);
    }

    private void showChest() {
        boolean secretFound = progress().getBoolean(KEY_SECRET_FOUND, false);
        String footer = secretFound
                ? "Cofre abierto: aquí se guardan las cositas importantes."
                : "Falta abrir el mensaje secreto. Pista: toca 5 veces la ranita.";
        showListScreen("Cofre bonito", chestItems(), DoodleMascotView.LOCK, footer, "Sorpresa semanal", this::showWeeklySecret);
    }

    private void showPlaylist() {
        String[] songs = {
                "Hoy toca cantar bajito.",
                "Hoy toca bailar tantito.",
                "Hoy toca una canción tranquila.",
                "Hoy toca una canción alegre.",
                "Hoy toca una que de risa.",
                "Hoy toca una para caminar.",
                "Hoy toca una para pensar bonito."
        };
        int today = daysSince(0);
        showListScreen("Playlist", dailyDanceItems(today), DoodleMascotView.BIRD, "Pista del día: " + pickDaily(songs, today), "Volver a bailar", this::showPlaylist);
    }



    private void showDiary() {
        JSONArray entries = diaryEntries();
        LinearLayout content = baseContent();
        content.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(22), dp(24), dp(22), dp(20));
        header.setBackground(ui.glassCard(32));
        content.addView(header, matchWrap());
        
        TextView title = text("Nuestro Diario", 32, true, ui.getAccent());
        title.setGravity(Gravity.CENTER);
        header.addView(title, matchWrap());

        Button add = primaryButton("Escribir una nota ✍️");
        add.setOnClickListener(v -> promptDiaryEntry());
        header.addView(add, wideButtonParams());

        if (entries.length() == 0) {
            TextView empty = text("Un rinconcito para guardar lo que sentimos.", 17, false, INK);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(20), dp(40), dp(20), dp(40));
            content.addView(empty, matchWrap());
        } else {
            for (int i = entries.length() - 1; i >= 0; i--) {
                JSONObject entry = entries.optJSONObject(i);
                if (entry != null) content.addView(diaryCard(entry), matchWrap());
            }
        }

        setScene(content);
    }

    private LinearLayout diaryCard(JSONObject entry) {
        final String entryText = entry.optString("text");
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(20), dp(20), dp(20));
        card.setBackground(ui.glassCard(24));
        card.setElevation(dp(4));
        LinearLayout.LayoutParams lp = matchWrap();
        lp.setMargins(0, dp(12), 0, dp(4));
        card.setLayoutParams(lp);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(top, matchWrap());

        TextView date = text(entry.optString("date"), 14, true, TEAL);
        top.addView(date, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView star = text(entry.optBoolean("fav", false) ? "❤️" : "🤍", 20, false, ui.getAccent());
        star.setPadding(dp(10), 0, 0, 0);
        star.setOnClickListener(v -> toggleDiaryFav(entryText));
        top.addView(star);

        TextView note = text(entryText, 18, false, INK);
        note.setLineSpacing(dp(4), 1.1f);
        note.setPadding(0, dp(10), 0, 0);
        card.addView(note, matchWrap());
        
        return card;
    }

    private void toggleDiaryFav(String text) {
        try {
            JSONArray entries = diaryEntries();
            for(int i=0; i<entries.length(); i++) {
                JSONObject e = entries.getJSONObject(i);
                if (e.optString("text").equals(text)) {
                    e.put("fav", !e.optBoolean("fav", false));
                    break;
                }
            }
            progress().edit().putString(KEY_DIARY, entries.toString()).apply();
            showDiary();
        } catch (Exception ignored) {}
    }

    private void promptDiaryEntry() {
        showTextDialog("Querido diario...", "Como te sientes hoy?", "", 5, value -> {
            if (value.trim().isEmpty()) return;
            saveDiaryEntry(value.trim());
        });
    }

    private void saveDiaryEntry(String text) {
        try {
            JSONArray entries = diaryEntries();
            JSONObject entry = new JSONObject();
            entry.put("date", formatMemoryDate(System.currentTimeMillis()));
            entry.put("text", text);
            entries.put(entry);
            progress().edit().putString(KEY_DIARY, entries.toString()).apply();
            feedback(true);
            showDiary();
        } catch (Exception ignored) {}
    }

    private JSONArray diaryEntries() {
        try { return new JSONArray(progress().getString(KEY_DIARY, "[]")); }
        catch (Exception e) { return new JSONArray(); }
    }

    private void showAchievements() {
        showListScreen("Logros", achievementItems(), DoodleMascotView.HEARTS, "Progreso guardado en este telefono.", "Repetir juego", this::showCards);
    }

    private void showAlbumGallery() {
        JSONArray memories = memories();
        LinearLayout content = baseContent();
        content.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(22), dp(24), dp(22), dp(24));
        header.setBackground(ui.glassCard(32));
        content.addView(header, matchWrap());

        TextView title = text("Nuestro Album", 32, true, ROSE);
        title.setGravity(Gravity.CENTER);
        header.addView(title, matchWrap());

        TextView subtitle = text(memories.length() == 0 ? "Guarda tus fotos favoritas aqui." : "Recuerdos guardados: " + memories.length(), 15, true, TEAL);
        subtitle.setGravity(Gravity.CENTER);
        header.addView(subtitle, matchWrap());

        Button add = primaryButton("Agregar nueva foto 📸");
        add.setOnClickListener(v -> pickMemoryPhoto());
        header.addView(add, wideButtonParams());

        LinearLayout tools = menuRow();
        content.addView(tools, matchWrap());

        Button calendar = secondaryButton("Calendario 🗓️");
        calendar.setOnClickListener(v -> showMemoryCalendar());
        tools.addView(calendar, buttonParams());

        Button favorites = secondaryButton("Favoritos ❤️");
        favorites.setOnClickListener(v -> showFavoriteMemories());
        tools.addView(favorites, buttonParams());

        if (memories.length() == 0) {
            TextView empty = text("Todavía no hay fotos guardadas.", 17, false, INK);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(20), dp(50), dp(20), dp(50));
            content.addView(empty, matchWrap());
        } else {
            for (int i = memories.length() - 1; i >= 0; i--) {
                JSONObject memory = memories.optJSONObject(i);
                if (memory != null) content.addView(memoryCard(memory, i), matchWrap());
            }
        }

        setScene(content);
    }

    private LinearLayout memoryCard(JSONObject memory, int index) {
        final String memoryId = memoryId(memory, index);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(ui.glassCard(32));
        card.setElevation(dp(8));
        LinearLayout.LayoutParams params = matchWrap();
        params.setMargins(0, dp(14), 0, dp(14));
        card.setLayoutParams(params);

        // Header: Date and Favorite Star
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(header, matchWrap());

        TextView date = text(memory.optString("date", "Recuerdo"), 15, true, TEAL);
        header.addView(date, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (memory.optBoolean("favorite", false)) {
            TextView fav = text("❤️", 18, true, ROSE);
            header.addView(fav);
        }

        FrameLayout photoFrame = new FrameLayout(this);
        photoFrame.setPadding(dp(2), dp(2), dp(2), dp(2));
        photoFrame.setBackground(ui.round(Color.argb(30, 0, 0, 0), 0, 0, 24));
        LinearLayout.LayoutParams frameParams = matchWrap();
        frameParams.height = dp(240);
        frameParams.setMargins(0, dp(12), 0, dp(12));
        card.addView(photoFrame, frameParams);

        RoundedPhotoView image = new RoundedPhotoView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        File file = new File(memory.optString("path", ""));
        loadPhotoAsync(image, file, 720, 480);
        photoFrame.addView(image, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        
        // Draw Stickers
        JSONArray stickers = memory.optJSONArray("stickers");
        if (stickers != null) {
            for (int s=0; s<stickers.length(); s++) {
                JSONObject sticker = stickers.optJSONObject(s);
                TextView sv = text(sticker.optString("type").equals("heart") ? "❤" : "★", 22, true, AppColors.GOLD);
                FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(dp(36), dp(36));
                slp.leftMargin = (int)(sticker.optDouble("x") * dp(220));
                slp.topMargin = (int)(sticker.optDouble("y") * dp(220));
                photoFrame.addView(sv, slp);
            }
        }

        TextView note = text(memory.optString("note", "Sin notita"), 18, true, INK);
        note.setGravity(Gravity.CENTER);
        note.setLineSpacing(dp(4), 1.1f);
        note.setPadding(0, 0, 0, dp(14));
        card.addView(note, matchWrap());

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);
        card.addView(actions, matchWrap());

        actions.addView(memoryActionButton(memory.optBoolean("favorite", false) ? "❤️" : "🤍", () -> toggleMemoryFavorite(memoryId)), compactActionParams());
        actions.addView(memoryActionButton("🎨", () -> addStickerToMemory(memoryId)), compactActionParams());
        actions.addView(memoryActionButton("📝", () -> promptEditMemoryNote(memoryId)), compactActionParams());
        actions.addView(memoryActionButton("🗑️", () -> confirmDeleteMemory(memoryId)), compactActionParams());

        image.setOnClickListener(v -> showMemoryDetail(memory, memoryId));
        return card;
    }

    private Button memoryActionButton(String emoji, Runnable action) {
        Button b = secondaryButton(emoji);
        b.setTextSize(20);
        b.setPadding(0, 0, 0, 0);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private LinearLayout.LayoutParams compactActionParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        lp.setMargins(dp(4), 0, dp(4), 0);
        return lp;
    }

    private void addStickerToMemory(String memoryId) {
        JSONArray memories = memories();
        int index = findMemoryIndex(memories, memoryId);
        JSONObject memory = memories.optJSONObject(index);
        if (memory == null) return;
        try {
            JSONArray stickers = memory.optJSONArray("stickers");
            if (stickers == null) { stickers = new JSONArray(); memory.put("stickers", stickers); }
            JSONObject s = new JSONObject();
            s.put("type", random.nextBoolean() ? "heart" : "star");
            s.put("x", random.nextDouble() * 0.8);
            s.put("y", random.nextDouble() * 0.8);
            stickers.put(s);
            saveMemories(memories);
            showAlbumGallery();
        } catch (Exception ignored) {}
    }

    private void pickMemoryPhoto() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_PICK_PHOTO);
    }

    private void promptMemoryNote(Uri photoUri) {
        showTextDialog("Notita del recuerdo", "Que hicieron ese dia?", "", 2, value -> saveMemory(photoUri, value.trim()));
    }

    private void saveMemory(Uri photoUri, String note) {
        photoSaver.execute(() -> {
            File target = null;
            try {
            File dir = new File(getFilesDir(), "memories");
            if (!dir.exists() && !dir.mkdirs()) throw new Exception("Memory directory creation failed");
            String fileName = "memory_" + System.currentTimeMillis() + ".jpg";
            target = new File(dir, fileName);
            saveScaledPhoto(photoUri, target);

            JSONObject memory = new JSONObject();
            long now = System.currentTimeMillis();
            memory.put("path", target.getAbsolutePath());
            memory.put("id", fileName);
            memory.put("date", formatMemoryDate(now));
            memory.put("dayKey", formatMemoryDayKey(now));
            memory.put("note", note.isEmpty() ? "Un recuerdo bonito." : note);
            memory.put("favorite", false);
            JSONArray memories = memories();
            memories.put(memory);
            saveMemories(memories);
            runOnUiThread(() -> {
                feedback(true);
                showAlbumGallery();
            });
            } catch (Exception e) {
                if (target != null && target.exists()) target.delete();
                runOnUiThread(() -> showSimpleDoodle("No se pudo guardar", "Intenta elegir otra foto.", DoodleMascotView.ENVELOPE));
            }
        });
    }

    private void saveScaledPhoto(Uri photoUri, File target) throws Exception {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream input = getContentResolver().openInputStream(photoUri)) {
            BitmapFactory.decodeStream(input, null, bounds);
        }

        int sample = 1;
        int maxSide = Math.max(bounds.outWidth, bounds.outHeight);
        while (maxSide / sample > 1280) sample *= 2;

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        Bitmap bitmap;
        try (InputStream input = getContentResolver().openInputStream(photoUri)) {
            bitmap = BitmapFactory.decodeStream(input, null, options);
        }
        if (bitmap == null) throw new Exception("Image decode failed");
        try (FileOutputStream output = new FileOutputStream(target)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 86, output);
        } finally {
            bitmap.recycle();
        }
    }

    private void showMemoryDetail(JSONObject memory, String memoryId) {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(20), dp(22), dp(20), dp(20));
        panel.setBackground(ui.gradientRound(Color.WHITE, Color.rgb(255, 252, 255), 0, 0, 32));
        panel.setElevation(dp(8));
        content.addView(panel, matchWrap());

        FrameLayout photoFrame = new FrameLayout(this);
        photoFrame.setPadding(dp(4), dp(4), dp(4), dp(4));
        photoFrame.setBackground(ui.gradientRound(Color.WHITE, Color.rgb(240, 240, 255), 0, 0, 24));
        LinearLayout.LayoutParams imageParams = matchWrap();
        imageParams.height = dp(380);
        panel.addView(photoFrame, imageParams);

        RoundedPhotoView image = new RoundedPhotoView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        File file = new File(memory.optString("path", ""));
        loadPhotoAsync(image, file, 1080, 720);
        photoFrame.addView(image, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (memory.optBoolean("favorite", false)) {
            TextView star = text("★", 28, true, Color.rgb(255, 230, 100));
            star.setGravity(Gravity.CENTER);
            star.setBackground(ui.round(Color.argb(160, 0, 0, 0), 0, 0, 24));
            FrameLayout.LayoutParams starParams = new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.RIGHT | Gravity.TOP);
            starParams.setMargins(0, dp(12), dp(12), 0);
            photoFrame.addView(star, starParams);
        }

        TextView date = text(memory.optString("date", "Sin fecha"), 17, true, TEAL);
        date.setGravity(Gravity.CENTER);
        panel.addView(date, matchWrap());

        TextView note = text(memory.optString("note", "Sin notita"), 22, true, INK);
        note.setGravity(Gravity.CENTER);
        note.setLineSpacing(dp(6), 1.0f);
        note.setPadding(dp(12), dp(14), dp(12), dp(14));
        panel.addView(note, matchWrap());

        Button favorite = secondaryButton(memory.optBoolean("favorite", false) ? "Quitar favorito" : "Marcar favorito");
        favorite.setOnClickListener(v -> toggleMemoryFavorite(memoryId));
        panel.addView(favorite, wideButtonParams());

        Button edit = secondaryButton("Editar notita");
        edit.setOnClickListener(v -> promptEditMemoryNote(memoryId));
        panel.addView(edit, wideButtonParams());

        Button back = primaryButton("Volver");
        back.setOnClickListener(v -> showAlbumGallery());
        panel.addView(back, wideButtonParams());
        setScene(content);
    }

    private void showMemoryCalendar() {
        JSONArray memories = memories();
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);
        LinearLayout panel = mainPanel(Color.rgb(245, 255, 245), TEAL);
        content.addView(panel, matchWrap());

        TextView title = text("Calendario", 32, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        if (memories.length() == 0) {
            TextView empty = text("Cuando agregues fotos, aquí aparecerán sus días.", 17, true, INK);
            empty.setGravity(Gravity.CENTER);
            panel.addView(empty, matchWrap());
        } else {
            for (int i = memories.length() - 1; i >= 0; i--) {
                JSONObject memory = memories.optJSONObject(i);
                if (memory == null) continue;
                TextView row = text(memory.optString("date", "Sin fecha") + "\n" + memory.optString("note", "Sin notita"), 17, true, INK);
                row.setGravity(Gravity.CENTER);
                row.setLineSpacing(dp(5), 1.0f);
                row.setPadding(dp(16), dp(12), dp(16), dp(12));
                row.setBackground(ui.glassCard(20));
                LinearLayout.LayoutParams rowParams = matchWrap();
                rowParams.setMargins(0, dp(6), 0, dp(6));
                panel.addView(row, rowParams);
            }
        }

        Button back = primaryButton("Volver");
        back.setOnClickListener(v -> showAlbumGallery());
        panel.addView(back, wideButtonParams());
        setScene(content);
    }

    private void showFavoriteMemories() {
        JSONArray memories = memories();
        LinearLayout content = baseContent();
        content.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        LinearLayout panel = mainPanel(Color.rgb(255, 245, 250), ROSE);
        content.addView(panel, matchWrap());

        TextView title = text("Favoritos", 32, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        int count = 0;
        for (int i = memories.length() - 1; i >= 0; i--) {
            JSONObject memory = memories.optJSONObject(i);
            if (memory != null && memory.optBoolean("favorite", false)) {
                panel.addView(memoryCard(memory, i), matchWrap());
                count++;
            }
        }
        if (count == 0) {
            TextView empty = text("Aun no hay recuerdos favoritos.", 17, true, INK);
            empty.setGravity(Gravity.CENTER);
            panel.addView(empty, matchWrap());
        }

        Button back = primaryButton("Volver");
        back.setOnClickListener(v -> showAlbumGallery());
        panel.addView(back, wideButtonParams());
        setScene(content);
    }

    private int favoriteMemoryCount() {
        JSONArray memories = memories();
        int count = 0;
        for (int i = 0; i < memories.length(); i++) {
            JSONObject memory = memories.optJSONObject(i);
            if (memory != null && memory.optBoolean("favorite", false)) count++;
        }
        return count;
    }

    private void showWeeklySecret() {
        int week = Calendar.getInstance().get(Calendar.WEEK_OF_YEAR);
        String secret = pickDaily(Content.WEEKLY_SECRETS, week);
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = mainPanel(Color.rgb(255, 248, 245), ROSE);
        content.addView(panel, matchWrap());

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.LOCK);
        panel.addView(mascot, matchWrap());

        TextView title = text("Sorpresa semanal", 30, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        TextView body = text(secret, 20, true, INK);
        body.setGravity(Gravity.CENTER);
        body.setLineSpacing(dp(6), 1.0f);
        body.setPadding(dp(18), dp(20), dp(18), dp(20));
        body.setBackground(ui.gradientRound(Color.rgb(255, 252, 240), Color.rgb(255, 248, 240), 0, 0, 24));
        panel.addView(body, matchWrap());

        Button back = primaryButton("Volver");
        back.setOnClickListener(v -> showChest());
        panel.addView(back, wideButtonParams());
        setScene(content);
    }

    private void promptEditMemoryNote(String memoryId) {
        JSONArray memories = memories();
        int index = findMemoryIndex(memories, memoryId);
        JSONObject memory = memories.optJSONObject(index);
        if (memory == null) return;
        showTextDialog("Editar notita", "Notita", memory.optString("note", ""), 2, value -> {
                    try {
                        memory.put("note", value.trim());
                        saveMemories(memories);
                    } catch (JSONException ignored) {
                    }
                    showAlbumGallery();
                });
    }

    private void toggleMemoryFavorite(String memoryId) {
        JSONArray memories = memories();
        int index = findMemoryIndex(memories, memoryId);
        JSONObject memory = memories.optJSONObject(index);
        if (memory == null) return;
        try {
            memory.put("favorite", !memory.optBoolean("favorite", false));
            saveMemories(memories);
        } catch (JSONException ignored) {
        }
        showAlbumGallery();
    }

    private void confirmDeleteMemory(String memoryId) {
        showConfirmDialog("Borrar recuerdo", "Se quitara solamente esta foto del album.", "Borrar", () -> deleteMemory(memoryId));
    }

    private void deleteMemory(String memoryId) {
        JSONArray memories = memories();
        JSONArray updated = new JSONArray();
        File fileToDelete = null;
        for (int i = 0; i < memories.length(); i++) {
            JSONObject memory = memories.optJSONObject(i);
            if (memory != null && memoryId(memory, i).equals(memoryId)) {
                fileToDelete = new File(memory.optString("path", ""));
                continue;
            }
            if (memory != null) updated.put(memory);
        }
        if (updated.length() == memories.length()) return;
        saveMemories(updated);
        if (fileToDelete != null && fileToDelete.exists()) {
            fileToDelete.delete();
        }
        showAlbumGallery();
    }

    private JSONArray memories() {
        String raw = progress().getString(KEY_MEMORIES, "[]");
        try {
            return new JSONArray(raw);
        } catch (JSONException e) {
            try {
                return new JSONArray(progress().getString(KEY_MEMORIES_BACKUP, "[]"));
            } catch (JSONException ignored) {
                return new JSONArray();
            }
        }
    }

    private void saveMemories(JSONArray memories) {
        SharedPreferences prefs = progress();
        String previous = prefs.getString(KEY_MEMORIES, "[]");
        prefs.edit()
                .putString(KEY_MEMORIES_BACKUP, previous)
                .putString(KEY_MEMORIES, memories.toString())
                .apply();
    }

    private String memoryId(JSONObject memory, int fallbackIndex) {
        String id = memory.optString("id", "");
        if (!id.isEmpty()) return id;
        String path = memory.optString("path", "");
        return path.isEmpty() ? "legacy_" + fallbackIndex : path;
    }

    private int findMemoryIndex(JSONArray memories, String memoryId) {
        for (int i = 0; i < memories.length(); i++) {
            JSONObject memory = memories.optJSONObject(i);
            if (memory != null && memoryId(memory, i).equals(memoryId)) return i;
        }
        return -1;
    }

    private void loadPhotoAsync(ImageView image, File file, int targetWidth, int targetHeight) {
        if (!file.exists()) return;
        photoLoader.execute(() -> {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= targetWidth
                    && bounds.outHeight / (sample * 2) >= targetHeight) {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(), options);
            if (bitmap != null) image.post(() -> {
                if (image.isAttachedToWindow()) image.setImageBitmap(bitmap);
                else bitmap.recycle();
            });
        });
    }

    private String formatMemoryDate(long time) {
        return new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date(time));
    }

    private String formatMemoryDayKey(long time) {
        return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date(time));
    }

    private void waterGarden() {
        int today = daysSince(0);
        int lastWatered = progress().getInt(KEY_GARDEN_WATERED_DAY, -1);
        int days = daysSince(progress().getLong(KEY_YES_AT, System.currentTimeMillis()));

        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = mainPanel(isNightTime() ? Color.rgb(235, 242, 255) : Color.rgb(245, 255, 245), TEAL);
        content.addView(panel, matchWrap());

        TextView title = text("Regar jardin", 30, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        activeGardenView = new DoodleGardenView(this);
        activeGardenView.setLilacTheme(progress().getBoolean(KEY_THEME_LILAC, false));
        activeGardenView.setGrowthDays(gardenGrowthDays(), false);
        activeGardenView.setPreviewMode(false);
        activeGardenView.setNight(isNightTime());
        activeGardenView.setDry(isGardenDry());
        activeGardenView.setClickable(true);
        
        if (realWmoCode != -1) {
            activeGardenView.setRealWeather(realWmoCode, realIsDay);
        }
        
        LinearLayout.LayoutParams gardenParams = matchWrap();
        gardenParams.setMargins(0, dp(10), 0, dp(6));
        panel.addView(activeGardenView, gardenParams);

        TextView status = text(gardenStatusText(lastWatered, today), 17, true, INK);
        status.setGravity(Gravity.CENTER);
        status.setLineSpacing(dp(5), 1.0f);
        LinearLayout.LayoutParams statusParams = matchWrap();
        statusParams.setMargins(0, dp(10), 0, dp(6));
        panel.addView(status, statusParams);

        Button water = primaryButton(lastWatered == today ? "Usar regadora otra vez" : "Usar regadora");
        water.setOnClickListener(v -> {
            boolean firstWaterToday = progress().getInt(KEY_GARDEN_WATERED_DAY, -1) != today;
            if (firstWaterToday) {
                int growth = progress().getInt(KEY_GARDEN_BONUS, 0) + 1;
                progress().edit()
                        .putInt(KEY_GARDEN_BONUS, growth)
                        .putInt(KEY_GARDEN_WATERED_DAY, today)
                        .apply();
                activeGardenView.setGrowthDays(growth);
            }
            activeGardenView.setDry(false);
            activeGardenView.water();
            status.setText(firstWaterToday ? "Listo. Hoy creció un poquito más." : "Un poquito más de agua para que siga feliz.");
            water.setText("Regado por hoy");
            feedback(true);
        });
        panel.addView(water, wideButtonParams());
        activeGardenView.setGardenListener(() -> water.performClick());

        Button back = secondaryButton("Volver");
        back.setOnClickListener(v -> showTogetherHome());
        panel.addView(back, wideButtonParams());

        setScene(content);
    }

    private String gardenStatusText(int lastWatered, int today) {
        if (lastWatered == today) {
            return isNightTime() ? "Ya lo regaste hoy. De noche las hojitas se cierran." : "Ya lo regaste hoy. De dia las hojitas se abren.";
        }
        if (lastWatered < 0) {
            return "Toca la regadora para darle su primer riego.";
        }
        if (today - lastWatered > 1) {
            return "Le falta agua. Algunas flores se estan secando.";
        }
        return "Hoy todavia necesita agua.";
    }

    private int gardenGrowthDays() {
        return progress().getInt(KEY_GARDEN_BONUS, 0);
    }

    private String gardenGrowthLabel() {
        int growth = gardenGrowthDays();
        int fullFlowers = growth / 4;
        int stage = growth % 4;
        String stageName;
        if (stage == 0) {
            stageName = "semillita";
        } else if (stage == 1) {
            stageName = "tallito";
        } else if (stage == 2) {
            stageName = "boton";
        } else {
            stageName = "casi flor";
        }
        return fullFlowers + " flores completas y una " + stageName;
    }

    private boolean isGardenDry() {
        int lastWatered = progress().getInt(KEY_GARDEN_WATERED_DAY, -1);
        return lastWatered >= 0 && daysSince(0) - lastWatered > 1;
    }

    private boolean isNightTime() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return hour >= 18 || hour < 6;
    }

    private void showAnsweredQuestion() {
        FrameLayout frame = baseFrame();
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(20), dp(24), dp(20), dp(24));
        frame.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout panel = mainPanel(Color.rgb(255, 250, 245), ROSE);
        content.addView(panel, matchWrap());

        TextView badge = pill("ya respondida", TEAL);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeParams.gravity = Gravity.CENTER_HORIZONTAL;
        badgeParams.setMargins(0, 0, 0, dp(16));
        panel.addView(badge, badgeParams);

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.FROG);
        panel.addView(mascot, matchWrap());

        TextView title = text(Content.QUESTION_TITLE, 32, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        TextView answer = text("Respondiste: Si, quiero.", 21, true, TEAL);
        answer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams answerParams = matchWrap();
        answerParams.setMargins(0, dp(18), 0, dp(14));
        panel.addView(answer, answerParams);

        Button next = primaryButton("Siguiente >");
        next.setOnClickListener(v -> showTogetherHome());
        panel.addView(next, wideButtonParams());

        showFrame(frame);
    }

    private LinearLayout mainPanel(int wash, int stroke) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(20), dp(22), dp(20), dp(20));
        panel.setBackground(ui.gradientRound(Color.WHITE, wash, 0, 0, 32));
        panel.setElevation(dp(8));
        return panel;
    }

    private void tapSecret() {
        secretTaps++;
        feedback(false);
        if (secretTaps >= 5) {
            secretTaps = 0;
            showSecret();
        }
    }

    private void showSecret() {
        progress().edit().putBoolean(KEY_SECRET_FOUND, true).apply();
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(20), dp(22), dp(20), dp(20));
        panel.setBackground(ui.gradientRound(Color.WHITE, Color.rgb(255, 245, 240), 0, 0, 32));
        panel.setElevation(dp(6));
        content.addView(panel, matchWrap());

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.FROG);
        panel.addView(mascot, matchWrap());

        TextView title = text("Mensaje secreto", 30, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        TextView body = text("Me gustas mas de lo que esta app alcanza a decir.", 19, true, INK);
        body.setGravity(Gravity.CENTER);
        body.setLineSpacing(dp(6), 1.0f);
        LinearLayout.LayoutParams bodyParams = matchWrap();
        bodyParams.setMargins(0, dp(18), 0, dp(14));
        panel.addView(body, bodyParams);

        Button back = primaryButton("Volver");
        back.setOnClickListener(v -> {
            if (progress().getBoolean(KEY_YES_ANSWERED, false)) {
                showTogetherHome();
            } else {
                showIntro();
            }
        });
        panel.addView(back, wideButtonParams());
        setScene(content);
        feedback(true);
    }

    private SharedPreferences progress() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    private int daysSince(long startMillis) {
        Calendar start = Calendar.getInstance();
        start.setTimeInMillis(startMillis);
        Calendar today = Calendar.getInstance();
        long elapsedDays = calendarDayNumber(today) - calendarDayNumber(start);
        return (int) Math.max(0, elapsedDays);
    }

    private boolean isBirthdayToday() {
        Calendar today = Calendar.getInstance();
        return today.get(Calendar.MONTH) == BIRTHDAY_MONTH && today.get(Calendar.DAY_OF_MONTH) == BIRTHDAY_DAY;
    }

    private boolean shouldShowBirthdayGate() {
        boolean proposalAlreadyAnswered = progress().getBoolean(KEY_YES_ANSWERED, false);
        boolean birthdayIntroDone = progress().getBoolean(KEY_BIRTHDAY_GATE_DONE, false);
        if (!proposalAlreadyAnswered && !birthdayIntroDone) return true;
        return isBirthdayToday() && !isBirthdayUnlockedToday();
    }

    private boolean isBirthdayUnlockedToday() {
        return progress().getInt(KEY_BIRTHDAY_UNLOCKED_DAY, -1) == daysSince(0);
    }

    private String relationshipCounter(long startMillis) {
        Calendar start = Calendar.getInstance();
        start.setTimeInMillis(startMillis);
        clearTime(start);

        Calendar today = Calendar.getInstance();
        clearTime(today);

        if (today.before(start)) return "Primer día juntos";

        int totalDays = (int) (calendarDayNumber(today) - calendarDayNumber(start));
        Calendar cursor = (Calendar) start.clone();
        int years = today.get(Calendar.YEAR) - start.get(Calendar.YEAR);
        cursor.add(Calendar.YEAR, years);
        if (cursor.after(today)) {
            years--;
            cursor = (Calendar) start.clone();
            cursor.add(Calendar.YEAR, years);
        }
        int months = (today.get(Calendar.YEAR) - cursor.get(Calendar.YEAR)) * 12
                + today.get(Calendar.MONTH) - cursor.get(Calendar.MONTH);
        Calendar monthCursor = (Calendar) cursor.clone();
        monthCursor.add(Calendar.MONTH, months);
        if (monthCursor.after(today)) {
            months--;
            monthCursor = (Calendar) cursor.clone();
            monthCursor.add(Calendar.MONTH, months);
        }
        int days = (int) (calendarDayNumber(today) - calendarDayNumber(monthCursor));

        if (years == 0 && months == 0) {
            if (totalDays == 0) return "Nuestro primer día";
            return totalDays + " días juntos";
        }

        return "Tiempo juntos: " + durationText(years, months, days);
    }

    private void clearTime(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }

    private String durationText(int years, int months, int days) {
        String[] parts = new String[3];
        int count = 0;
        if (years > 0) parts[count++] = durationPart(years, "año", "años");
        if (months > 0) parts[count++] = durationPart(months, "mes", "meses");
        if (days > 0) parts[count++] = durationPart(days, "día", "días");
        if (count == 0) return "Un día inolvidable";
        if (count == 1) return parts[0];
        if (count == 2) return parts[0] + " y " + parts[1];
        return parts[0] + ", " + parts[1] + " y " + parts[2];
    }

    private String durationPart(int value, String singular, String plural) {
        return value + " " + (value == 1 ? singular : plural);
    }

    private String dailyPhrase(int days) {
        return pickDaily(Content.DAILY_PHRASES, days);
    }

    private void showDailyNote(int days) {
        showSimpleDoodle("Notita de hoy", dailyNote(daysSince(0)), DoodleMascotView.ENVELOPE);
    }

    private String dailyNote(int day) {
        return pickDaily(Content.DAILY_NOTES, day);
    }

    private void showBadDay(int days) {
        showListScreen("Para un mal dia", dailyComfortItems(daysSince(0)), DoodleMascotView.FROG, null, null, null);
    }

    private String[] dailyComfortItems(int day) {
        return new String[]{pickDaily(Content.BAD_DAY_MESSAGES, day)};
    }

    private String[] dailyDanceItems(int day) {
        String[] items = new String[Content.DAILY_DANCE_DETAILS.length + 1];
        items[0] = dailyDanceMove(day);
        System.arraycopy(Content.DAILY_DANCE_DETAILS, 0, items, 1, Content.DAILY_DANCE_DETAILS.length);
        return items;
    }

    private String dailyDanceMove(int day) {
        return pickDaily(Content.DAILY_DANCE_MOVES, day);
    }

    private String pickDaily(String[] items, int day) {
        return items[Math.abs(day) % items.length];
    }

    private String[] chestItems() {
        int memories = memories().length();
        int favorites = favoriteMemoryCount();
        if (progress().getBoolean(KEY_SECRET_FOUND, false)) {
            return new String[]{"Respuesta guardada", "Mensaje secreto abierto", "Recuerdos: " + memories, "Favoritos: " + favorites, "Jardín: " + gardenGrowthLabel()};
        }
        if (System.currentTimeMillis() >= 0) {
            return new String[]{"Respuesta guardada", "Mensaje secreto cerrado", "Recuerdos: " + memories, "Favoritos: " + favorites, "Jardín: " + gardenGrowthLabel()};
        }
        if (progress().getBoolean(KEY_SECRET_FOUND, false)) {
            return new String[]{"Respuesta guardada", "Mensaje secreto abierto", "Jardín de Alexita", "Recuerdos bonitos"};
        }
        return new String[]{"Respuesta guardada", "Mensaje secreto cerrado", "Jardín de Alexita", "Recuerdos bonitos"};
    }

    private String[] achievementItems() {
        if (progress().getInt(KEY_GARDEN_BONUS, 0) > 0) {
            return new String[]{"Primer sí", "Primer día", "Jardín regado", "Rinconcito abierto"};
        }
        return new String[]{"Primer sí", "Primer día", "Jardín creciendo", "Rinconcito abierto"};
    }

    private void showAnniversarySurprise() {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        // Full screen fireworks background
        FrameLayout frame = new FrameLayout(this);
        frame.addView(new com.pregunta.especial.ui.PaperTextureView(this), matchWrap());
        frame.addView(new BirthdayFireworksView(this), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(24), dp(28), dp(24), dp(24));
        panel.setBackground(ui.glassCard(32));
        panel.setElevation(dp(12));
        frame.addView(panel, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        TextView title = text("¡Feliz Aniversario! ❤️", 32, true, ui.getAccent());
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        TextView body = text(Content.ANNIVERSARY_MESSAGE, 20, true, INK);
        body.setGravity(Gravity.CENTER);
        body.setLineSpacing(dp(6), 1.15f);
        body.setPadding(0, dp(20), 0, dp(24));
        panel.addView(body, matchWrap());

        Button close = secondaryButton("Cerrar con amor");
        close.setOnClickListener(v -> showTogetherHome());
        panel.addView(close, wideButtonParams());

        showFrame(frame);
    }

    private boolean isAnniversaryDay() {
        Calendar today = Calendar.getInstance();
        return today.get(Calendar.DAY_OF_MONTH) == 19;
    }

    private void showSettings() {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(22), dp(24), dp(22), dp(20));
        header.setBackground(ui.glassCard(32));
        content.addView(header, matchWrap());

        TextView title = text("Ajustes", 32, true, ui.getAccent());
        title.setGravity(Gravity.CENTER);
        header.addView(title, matchWrap());

        content.addView(settingSectionTitle("Personalización"));
        content.addView(settingRow("Nombre", partnerName(), "👤", this::promptPartnerName));
        content.addView(settingRow("Fecha de inicio", formatMemoryDate(startAt()), "📅", this::promptStartDate));
        
        boolean isLilac = progress().getBoolean(KEY_THEME_LILAC, false);
        content.addView(settingRow("Color del tema", isLilac ? "Lila" : "Rosa", "🎨", () -> {
            progress().edit().putBoolean(KEY_THEME_LILAC, !isLilac).apply();
            ui.setTheme(!isLilac);
            showAppShell(); // Full refresh for theme
        }));

        content.addView(settingSectionTitle("Sistema"));
        boolean soundOn = progress().getBoolean(KEY_SOUND, true);
        content.addView(settingRow("Sonidos", soundOn ? "Activados" : "Desactivados", "🔊", () -> {
            progress().edit().putBoolean(KEY_SOUND, !soundOn).apply();
            showSettings();
        }));

        boolean vibrationOn = progress().getBoolean(KEY_VIBRATION, true);
        content.addView(settingRow("Vibración", vibrationOn ? "Activada" : "Desactivada", "📳", () -> {
            progress().edit().putBoolean(KEY_VIBRATION, !vibrationOn).apply();
            showSettings();
        }));

        Button restart = secondaryButton("Reiniciar progreso ⚠️");
        restart.setOnClickListener(v -> confirmRestartFirst());
        LinearLayout.LayoutParams restartParams = wideButtonParams();
        restartParams.topMargin = dp(32);
        content.addView(restart, restartParams);

        setScene(content);
    }

    private TextView settingSectionTitle(String title) {
        TextView tv = text(title, 15, true, TEAL);
        tv.setPadding(dp(8), dp(24), 0, dp(12));
        return tv;
    }

    private LinearLayout settingRow(String label, String value, String iconEmoji, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(20), dp(16), dp(20), dp(16));
        row.setBackground(ui.glassCard(24));
        row.setClickable(true);
        row.setFocusable(true);
        LinearLayout.LayoutParams lp = matchWrap();
        lp.setMargins(0, 0, 0, dp(10));
        row.setLayoutParams(lp);

        TextView icon = text(iconEmoji, 22, false, INK);
        icon.setPadding(0, 0, dp(16), 0);
        row.addView(icon);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        textCol.addView(text(label, 17, true, INK));
        textCol.addView(text(value, 14, false, TEAL));

        TextView arrow = text(">", 18, true, Color.LTGRAY);
        row.addView(arrow);

        row.setOnClickListener(v -> action.run());
        return row;
    }

    private String partnerName() {
        return progress().getString(KEY_PARTNER_NAME, "Alexita");
    }

    private long startAt() {
        long fallback = progress().getLong(KEY_YES_AT, System.currentTimeMillis());
        return progress().getLong(KEY_START_AT, fallback);
    }

    private void promptPartnerName() {
        showTextDialog("Nombre", "Nombre", partnerName(), 1, value -> {
                    value = value.trim();
                    if (!value.isEmpty()) progress().edit().putString(KEY_PARTNER_NAME, value).apply();
                    showSettings();
                });
    }

    private long calendarDayNumber(Calendar calendar) {
        Calendar utcDate = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"), Locale.US);
        utcDate.clear();
        utcDate.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        return TimeUnit.MILLISECONDS.toDays(utcDate.getTimeInMillis());
    }

    private void promptStartDate() {
        showTextDialog("Fecha de inicio", "dd/MM/yyyy", formatMemoryDate(startAt()), 1, value -> {
                    Long date = parseDate(value.trim());
                    if (date != null) progress().edit().putLong(KEY_START_AT, date).apply();
                    showSettings();
                });
    }

    private Long parseDate(String value) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            format.setLenient(false);
            Date date = format.parse(value);
            return date == null ? null : date.getTime();
        } catch (Exception e) {
            return null;
        }
    }

    private void showTextDialog(String titleText, String hint, String initialValue, int minLines, TextCallback callback) {
        AlertDialog dialog = new AlertDialog.Builder(this).create();
        LinearLayout panel = dialogPanel(titleText);
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setText(initialValue);
        input.setMinLines(minLines);
        input.setSingleLine(minLines <= 1);
        input.setTextColor(INK);
        input.setHintTextColor(Color.rgb(160, 150, 155));
        input.setPadding(dp(16), dp(12), dp(16), dp(12));
        input.setBackground(ui.round(Color.rgb(250, 252, 255), 0, 0, 20));
        panel.addView(input, matchWrap());
        dialogActions(panel, dialog, "Guardar", () -> callback.onText(input.getText().toString()));
        showStyledDialog(dialog, panel);
    }

    private void showConfirmDialog(String titleText, String message, String positiveText, Runnable action) {
        AlertDialog dialog = new AlertDialog.Builder(this).create();
        LinearLayout panel = dialogPanel(titleText);
        TextView body = text(message, 17, true, INK);
        body.setGravity(Gravity.CENTER);
        body.setLineSpacing(dp(5), 1.0f);
        body.setPadding(dp(16), dp(14), dp(16), dp(14));
        body.setBackground(ui.gradientRound(Color.rgb(255, 253, 245), Color.rgb(255, 248, 245), 0, 0, 20));
        panel.addView(body, matchWrap());
        dialogActions(panel, dialog, positiveText, action);
        showStyledDialog(dialog, panel);
    }

    private LinearLayout dialogPanel(String titleText) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(22), dp(20), dp(20));
        panel.setBackground(ui.gradientRound(Color.WHITE, Color.rgb(255, 248, 245), 0, 0, 28));
        TextView title = text(titleText, 24, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());
        return panel;
    }

    private void dialogActions(LinearLayout panel, AlertDialog dialog, String positiveText, Runnable action) {
        LinearLayout row = menuRow();
        LinearLayout.LayoutParams rowParams = matchWrap();
        rowParams.setMargins(0, dp(14), 0, 0);
        panel.addView(row, rowParams);

        Button cancel = secondaryButton("Cancelar");
        cancel.setOnClickListener(v -> dialog.dismiss());
        row.addView(cancel, compactButtonParams());

        Button ok = primaryButton(positiveText);
        ok.setOnClickListener(v -> {
            dialog.dismiss();
            action.run();
        });
        row.addView(ok, compactButtonParams());
    }

    private void showStyledDialog(AlertDialog dialog, View panel) {
        dialog.setView(panel);
        dialog.setOnShowListener(d -> {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
        });
        dialog.show();
    }

    private void confirmRestartFirst() {
        showConfirmDialog("¿Estás segura?", "Se va a borrar el progreso del juego.", "Sí", this::confirmRestartSecond);
    }

    private void confirmRestartSecond() {
        showConfirmDialog("Última confirmación", "¿Segura, segura? Esta acción no se puede deshacer.", "Sí, reiniciar", () -> {
                    String album = progress().getString(KEY_MEMORIES, "[]");
                    String albumBackup = progress().getString(KEY_MEMORIES_BACKUP, album);
                    progress().edit().clear()
                            .putString(KEY_MEMORIES, album)
                            .putString(KEY_MEMORIES_BACKUP, albumBackup)
                            .apply();
                    showIntro();
                });
    }

    private void showReward(String titleText, String buttonText, Runnable nextScreen) {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(24), dp(28), dp(24), dp(28));
        panel.setBackground(ui.gradientRound(Color.WHITE, Color.rgb(245, 255, 250), 0, 0, 32));
        panel.setElevation(dp(6));
        content.addView(panel, matchWrap());

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.HEARTS);
        panel.addView(mascot, matchWrap());

        TextView title = text(titleText, 36, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        Button next = primaryButton(buttonText);
        next.setOnClickListener(v -> nextScreen.run());
        panel.addView(next, wideButtonParams());
        setScene(content);
        feedback(true);
    }

    private void missionHeader(LinearLayout content, String eyebrowText, String titleText, String subtitleText) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER_HORIZONTAL);
        header.setPadding(dp(16), dp(18), dp(16), dp(16));
        header.setBackground(ui.gradientRound(Color.WHITE, Color.rgb(255, 250, 248), 0, 0, 28));
        header.setElevation(dp(6));
        LinearLayout.LayoutParams headerParams = matchWrap();
        headerParams.setMargins(0, 0, 0, dp(16));
        content.addView(header, headerParams);

        if (eyebrowText.length() > 0) {
            TextView eyebrow = pill(eyebrowText, TEAL);
            LinearLayout.LayoutParams eyebrowParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            eyebrowParams.gravity = Gravity.CENTER_HORIZONTAL;
            eyebrowParams.setMargins(0, 0, 0, dp(12));
            header.addView(eyebrow, eyebrowParams);
        }

        int mascotType;
        if (activeStep == MissionStep.CARDS) {
            mascotType = DoodleMascotView.ENVELOPE;
        } else if (activeStep == MissionStep.MEMORY) {
            mascotType = DoodleMascotView.FLOWERS;
        } else if (activeStep == MissionStep.WHEEL) {
            mascotType = DoodleMascotView.BIRD;
        } else if (activeStep == MissionStep.LIGHTS) {
            mascotType = DoodleMascotView.STARS;
        } else {
            mascotType = DoodleMascotView.LOCK;
        }
        DoodleMascotView mascot = new DoodleMascotView(this, mascotType);
        LinearLayout.LayoutParams mascotParams = matchWrap();
        mascotParams.setMargins(0, 0, 0, dp(8));
        header.addView(mascot, mascotParams);

        TextView title = text(titleText, 28, true, ROSE);
        title.setGravity(Gravity.CENTER);
        header.addView(title, matchWrap());

        TextView subtitle = text(subtitleText, 16, false, INK);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setLineSpacing(dp(4), 1.0f);
        LinearLayout.LayoutParams subParams = matchWrap();
        subParams.setMargins(dp(2), dp(10), dp(2), dp(14));
        header.addView(subtitle, subParams);

        MissionProgressView progress = new MissionProgressView(this);
        progress.setProgress(activeStep, MissionStep.TOTAL);
        LinearLayout.LayoutParams progressParams = matchWrap();
        progressParams.setMargins(0, 0, 0, 0);
        header.addView(progress, progressParams);
    }

    private LinearLayout introPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(14), dp(16), dp(14));
        panel.setBackground(ui.gradientRound(Color.WHITE, Color.rgb(255, 252, 248), 0, 0, 24));
        panel.setElevation(dp(4));
        LinearLayout.LayoutParams params = matchWrap();
        params.setMargins(0, dp(12), 0, dp(10));
        panel.setLayoutParams(params);

        String[] labels = {"Tarjetas", "Memoria", "Ruleta", "Luces", "Candado"};
        for (int i = 0; i < labels.length; i++) {
            TextView row = text("0" + (i + 1) + "  " + labels[i], 14, true, INK);
            row.setPadding(dp(10), dp(7), dp(10), dp(7));
            if (i % 2 == 0) row.setBackground(ui.round(Color.rgb(255, 250, 245), 0, 0, 16));
            panel.addView(row, matchWrap());
        }
        return panel;
    }

    private FrameLayout baseFrame() {
        FrameLayout frame = new FrameLayout(this);
        FloatingHeartsView hearts = new FloatingHeartsView(this);
        hearts.setLilacTheme(progress().getBoolean(KEY_THEME_LILAC, false));
        frame.addView(hearts, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return frame;
    }

    private LinearLayout baseContent() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        // Aumentamos el padding lateral (24dp) y superior (54dp para librar la barra)
        content.setPadding(dp(24), dp(54), dp(24), dp(24));
        return content;
    }

    private void setScene(LinearLayout content) {
        setScene(content, true);
    }

    private void setScene(LinearLayout content, boolean addToHistory) {
        if (activeTab != -1 && contentContainer != null) {
            if (addToHistory && contentContainer.getChildCount() > 0) {
                View current = contentContainer.getChildAt(0);
                if (current instanceof ScrollView) {
                    View inner = ((ScrollView) current).getChildAt(0);
                    if (inner != content && inner instanceof LinearLayout) {
                        tabSubHistory.add((LinearLayout) inner);
                    }
                }
            }
            contentContainer.removeAllViews();
            ScrollView scroll = new ScrollView(this);
            scroll.setFillViewport(true);
            scroll.addView(content, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            contentContainer.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            content.setAlpha(0f);
            content.animate().alpha(1f).setDuration(300).start();
            return;
        }
        FrameLayout frame = baseFrame();
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(content, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        frame.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        showFrame(frame);
    }

    private void showAppShell() {
        activeTab = -1; // Reset to allow initial switch
        FrameLayout root = new FrameLayout(this);
        root.addView(new com.pregunta.especial.ui.PaperTextureView(this), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        
        FloatingHeartsView hearts = new FloatingHeartsView(this);
        hearts.setLilacTheme(progress().getBoolean(KEY_THEME_LILAC, false));
        root.addView(hearts, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        // Añadimos padding superior al contenedor principal para respetar la barra de estado
        shell.setPadding(0, dp(34), 0, 0); 
        root.addView(shell, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        contentContainer = new FrameLayout(this);
        shell.addView(contentContainer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        navBar = createBottomNav();
        // Un poco más de altura y padding inferior a la barra para los gestos del sistema
        LinearLayout.LayoutParams navParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(80));
        shell.addView(navBar, navParams);

        setContentView(root);
        switchTab(TAB_HOME);
    }

    private LinearLayout createBottomNav() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER);
        bar.setBackground(ui.glassCard(0));
        bar.setElevation(dp(12));
        bar.setPadding(dp(10), dp(8), dp(10), dp(8));

        String[] labels = {"Inicio", "Diario", "Album", "Ajustes"};
        String[] icons = {"🏠", "📔", "📸", "⚙️"};
        
        for (int i = 0; i < 4; i++) {
            final int tabIndex = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setClickable(true);
            item.setFocusable(true);
            item.setPadding(dp(4), dp(4), dp(4), dp(4));
            
            TextView icon = text(icons[i], 24, false, INK);
            icon.setGravity(Gravity.CENTER);
            
            TextView label = text(labels[i], 10, true, INK);
            label.setGravity(Gravity.CENTER);
            
            item.addView(icon);
            item.addView(label);
            
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.gravity = Gravity.CENTER_VERTICAL;
            bar.addView(item, lp);
            
            item.setOnClickListener(v -> switchTab(tabIndex));
            item.setTag("tab_" + i);
        }
        return bar;
    }

    private void switchTab(int index) {
        if (activeTab == index) return;
        activeTab = index;
        tabSubHistory.clear();
        
        // Update selection visual
        for (int i = 0; i < 4; i++) {
            View item = navBar.findViewWithTag("tab_" + i);
            if (item instanceof LinearLayout) {
                float targetScale = (i == index) ? 1.15f : 1.0f;
                float targetAlpha = (i == index) ? 1.0f : 0.6f;
                item.animate().scaleX(targetScale).scaleY(targetScale).alpha(targetAlpha).setDuration(200).start();
                
                // Color highlight
                TextView label = (TextView) ((LinearLayout) item).getChildAt(1);
                label.setTextColor(i == index ? ui.getAccent() : INK);
            }
        }
        
        if (index == TAB_HOME) showTogetherHome();
        else if (index == TAB_DIARY) showDiary();
        else if (index == TAB_ALBUM) showAlbumGallery();
        else if (index == TAB_SETTINGS) showSettings();
    }

    private void showFrame(View frame) {
        if (currentScreen != null) {
            screenHistory.add(currentScreen);
            if (screenHistory.size() > 4) {
                screenHistory.remove(0);
            }
        }
        currentScreen = frame;
        setContentView(frame);
    }

    private TextView text(String value, int sp, boolean bold, int color) {
        return ui.text(value, sp, bold, color);
    }

    private TextView pill(String value, int color) {
        return ui.pill(value, color);
    }

    private Button primaryButton(String label) {
        return ui.primaryButton(label);
    }

    private Button secondaryButton(String label) {
        return ui.secondaryButton(label);
    }

    private Button menuButton(String label) {
        Button button = secondaryButton(label);
        button.setTextSize(13);
        button.setMinHeight(dp(40));
        return button;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return ui.matchWrap();
    }

    private LinearLayout.LayoutParams buttonParams() {
        return ui.buttonParams();
    }

    private LinearLayout.LayoutParams wideButtonParams() {
        return ui.wideButtonParams();
    }

    private LinearLayout menuRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.setPadding(0, dp(4), 0, 0);
        return row;
    }

    private LinearLayout.LayoutParams compactButtonParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(40), 1f);
        params.setMargins(dp(3), dp(3), dp(3), dp(3));
        return params;
    }

    private void moveNoButton() {
        if (noButton == null) return;
        feedback(false);
        float dx = random.nextInt(dp(180)) - dp(90);
        float dy = random.nextInt(dp(140)) - dp(70);
        noButton.animate().translationX(dx).translationY(dy).setDuration(250).start();
    }

    private void feedback(boolean success) {
        if (progress().getBoolean(KEY_SOUND, true)) {
            synchronized (this) {
                if (tone == null) {
                    try {
                        tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 45);
                    } catch (Exception ignored) {}
                }
                if (tone != null) {
                    tone.startTone(success ? ToneGenerator.TONE_PROP_ACK : ToneGenerator.TONE_PROP_BEEP, success ? 120 : 60);
                }
            }
        }
        if (!progress().getBoolean(KEY_VIBRATION, true)) return;
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator == null) return;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(success ? 60 : 30, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(success ? 60 : 30);
        }
    }

    private int dp(int value) {
        return ui.dp(value);
    }

    private int percent(int base, int value) {
        return ui.percent(base, value);
    }
}
