package com.pregunta.especial;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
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
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.pregunta.especial.data.Content;
import com.pregunta.especial.game.LockCode;
import com.pregunta.especial.game.MemoryDeck;
import com.pregunta.especial.game.MissionStep;
import com.pregunta.especial.ui.Animations;
import com.pregunta.especial.ui.BirthdayFireworksView;
import com.pregunta.especial.ui.DoodleGardenView;
import com.pregunta.especial.ui.DoodleMascotView;
import com.pregunta.especial.ui.DoodleWheelView;
import com.pregunta.especial.ui.FloatingHeartsView;
import com.pregunta.especial.ui.MissionProgressView;
import com.pregunta.especial.ui.UiKit;

import java.util.Calendar;
import java.util.Random;

import static com.pregunta.especial.ui.AppColors.CORAL;
import static com.pregunta.especial.ui.AppColors.GOLD;
import static com.pregunta.especial.ui.AppColors.INK;
import static com.pregunta.especial.ui.AppColors.PAPER;
import static com.pregunta.especial.ui.AppColors.ROSE;
import static com.pregunta.especial.ui.AppColors.SKY;
import static com.pregunta.especial.ui.AppColors.TEAL;

public class MainActivity extends Activity {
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ui = new UiKit(this);
        tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 45);
        if (shouldShowBirthdayGate()) {
            showBirthdayGate();
        } else if (progress().getBoolean(KEY_YES_ANSWERED, false)) {
            showTogetherHome();
        } else if (progress().getBoolean(KEY_FINAL_UNLOCKED, false)) {
            showQuestion();
        } else {
            showIntro();
        }
    }

    @Override
    protected void onDestroy() {
        if (tone != null) tone.release();
        super.onDestroy();
    }

    private void showIntro() {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setPadding(dp(16), dp(16), dp(16), dp(16));
        hero.setBackground(gradientRound(Color.WHITE, Color.rgb(255, 242, 236), Color.rgb(255, 213, 199), 1, 26));
        hero.setElevation(dp(6));
        content.addView(hero, matchWrap());

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.FROG);
        mascot.setOnClickListener(v -> tapSecret());
        hero.addView(mascot, matchWrap());

        TextView title = text("Para ti", 32, true, ROSE);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = matchWrap();
        titleParams.setMargins(0, dp(8), 0, 0);
        hero.addView(title, titleParams);

        TextView subtitle = text("Un mini juego bonito.", 17, false, INK);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setLineSpacing(dp(5), 1.0f);
        LinearLayout.LayoutParams subtitleParams = matchWrap();
        subtitleParams.setMargins(dp(4), dp(10), dp(4), dp(6));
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
            cardParams.setMargins(0, dp(4), 0, dp(6));
            content.addView(card, cardParams);
        }

        sealedButton = secondaryButton("Cerrado");
        sealedButton.setEnabled(false);
        sealedButton.setAlpha(0.55f);
        sealedButton.setOnClickListener(v -> showReward("Bien hecho", "Siguiente: memoria", this::showMemoryGame));
        content.addView(sealedButton, wideButtonParams());

        setScene(content);
    }

    private LinearLayout clueCard(int index) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        card.setMinimumHeight(dp(96));
        card.setElevation(dp(5));
        card.setBackground(gradientRound(Color.WHITE, index == 3 ? Color.rgb(238, 250, 247) : Color.rgb(255, 244, 240), index == 3 ? TEAL : Color.rgb(250, 197, 210), 1, 22));
        card.setClickable(true);

        TextView badge = pill(index == 3 ? "pista" : "cerrada", index == 3 ? TEAL : ROSE);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(dp(102), dp(32));
        badgeParams.gravity = Gravity.RIGHT;
        card.addView(badge, badgeParams);

        TextView title = text("Tarjeta " + (index + 1), 20, true, INK);
        title.setGravity(Gravity.LEFT);
        card.addView(title, matchWrap());

        TextView body = text("Toca", 16, false, Color.rgb(103, 88, 94));
        body.setGravity(Gravity.LEFT);
        body.setLineSpacing(dp(2), 1.0f);
        LinearLayout.LayoutParams bodyParams = matchWrap();
        bodyParams.topMargin = dp(8);
        card.addView(body, bodyParams);

        card.setOnClickListener(v -> {
            if (card.getTag() != null) return;
            card.setTag("open");
            openedCards++;
            feedback(false);
            badge.setText("abierta");
            title.setText(Content.CARD_TITLES[index]);
            body.setText(Content.CARD_MESSAGES[index]);
            card.setBackground(gradientRound(index == 3 ? Color.rgb(238, 250, 247) : Color.rgb(255, 250, 247), Color.WHITE, index == 3 ? TEAL : CORAL, 2, 22));
            Animations.pop(card);

            if (openedCards == 4 && sealedButton != null) {
                sealedButton.setText("Memoria");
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
        grid.setBackground(gradientRound(Color.WHITE, Color.rgb(246, 253, 250), Color.rgb(255, 218, 205), 1, 22));
        grid.setPadding(dp(6), dp(6), dp(6), dp(6));
        grid.setElevation(dp(4));
        for (int i = 0; i < memoryTiles.length; i++) {
            TextView tile = text("?", 26, true, ROSE);
            tile.setGravity(Gravity.CENTER);
            tile.setBackground(gradientRound(Color.WHITE, Color.rgb(255, 244, 240), Color.rgb(246, 186, 202), 1, 18));
            tile.setElevation(dp(4));
            tile.setClickable(true);
            tile.setTag("hidden");
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = dp(116);
            lp.height = dp(88);
            lp.setMargins(dp(5), dp(5), dp(5), dp(5));
            grid.addView(tile, lp);
            final int index = i;
            memoryTiles[i] = tile;
            tile.setOnClickListener(v -> revealMemory(index));
        }
        content.addView(grid);

        memoryStatus = text("Pares: 0/3", 17, true, TEAL);
        memoryStatus.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = matchWrap();
        statusParams.setMargins(0, dp(8), 0, dp(4));
        content.addView(memoryStatus, statusParams);

        Button next = secondaryButton("Cerrado");
        next.setEnabled(false);
        next.setAlpha(0.55f);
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
        tile.setBackground(gradientRound(TEAL, Color.rgb(70, 155, 145), TEAL, 0, 18));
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
        tile.setBackground(gradientRound(Color.WHITE, Color.rgb(255, 244, 240), Color.rgb(246, 186, 202), 1, 18));
    }

    private void showWheel() {
        activeStep = MissionStep.WHEEL;
        wheelSpins = 0;
        LinearLayout content = baseContent();
        content.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        missionHeader(content, "", "Ruleta", "Gira 5 veces.");

        wheelView = new DoodleWheelView(this);
        content.addView(wheelView, matchWrap());

        wheelReason = text("Toca girar", 24, true, INK);
        wheelReason.setGravity(Gravity.CENTER);
        wheelReason.setMinHeight(dp(78));
        wheelReason.setPadding(dp(12), dp(10), dp(12), dp(10));
        wheelReason.setBackground(gradientRound(Color.WHITE, Color.rgb(255, 247, 232), GOLD, 2, 26));
        wheelReason.setElevation(dp(6));
        LinearLayout.LayoutParams reasonParams = matchWrap();
        reasonParams.setMargins(0, dp(8), 0, dp(8));
        content.addView(wheelReason, reasonParams);

        Button spin = primaryButton("Girar");
        spin.setOnClickListener(v -> spinWheel(spin));
        content.addView(spin, wideButtonParams());

        wheelStatus = text("Giros: 0/5", 17, true, TEAL);
        wheelStatus.setGravity(Gravity.CENTER);
        content.addView(wheelStatus, matchWrap());

        wheelNextButton = secondaryButton("Cerrado");
        wheelNextButton.setEnabled(false);
        wheelNextButton.setAlpha(0.55f);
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
        spin.animate().rotationBy(360).setDuration(450).start();
        if (wheelStatus != null) wheelStatus.setText("Giros: " + Math.min(wheelSpins, 5) + "/5");
        if (wheelSpins >= 5 && wheelNextButton != null) {
            wheelNextButton.setText("Luces");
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
        sky.setBackground(gradientRound(SKY, Color.rgb(28, 79, 87), TEAL, 2, 24));
        sky.setElevation(dp(6));
        LinearLayout.LayoutParams skyParams = matchWrap();
        skyParams.height = dp(270);
        skyParams.setMargins(0, dp(6), 0, dp(10));
        content.addView(sky, skyParams);

        int[][] positions = {{16, 24}, {72, 18}, {48, 43}, {23, 67}, {78, 75}};
        for (int i = 0; i < positions.length; i++) {
            TextView light = text("*", 30, true, GOLD);
            light.setGravity(Gravity.CENTER);
            light.setBackground(gradientRound(Color.argb(72, 255, 255, 255), Color.argb(28, 247, 178, 103), GOLD, 1, 28));
            light.setElevation(dp(3));
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(56), dp(56));
            lp.leftMargin = percent(dp(240), positions[i][0]);
            lp.topMargin = percent(dp(292), positions[i][1]);
            sky.addView(light, lp);
            final int index = i;
            light.setOnClickListener(v -> collectLight(light, index));
        }

        lightStatus = text("Luces: 0/5", 17, true, TEAL);
        lightStatus.setGravity(Gravity.CENTER);
        content.addView(lightStatus, matchWrap());

        sealedButton = secondaryButton("Cerrado");
        sealedButton.setEnabled(false);
        sealedButton.setAlpha(0.55f);
        sealedButton.setOnClickListener(v -> showReward("Brillaste", "Siguiente: candado", this::showLock));
        content.addView(sealedButton, wideButtonParams());

        setScene(content);
    }

    private void collectLight(TextView light, int index) {
        if (light.getTag() != null) return;
        light.setTag("found");
        foundLights++;
            light.setText("sí");
        light.setTextSize(16);
        light.setTextColor(Color.WHITE);
        light.setBackground(gradientRound(ROSE, CORAL, GOLD, 2, 28));
        feedback(false);
        Animations.pop(light);

        if (lightStatus != null) {
            lightStatus.setText(Content.LIGHT_MESSAGES[index] + "  -  " + foundLights + "/5");
        }
        if (foundLights == 5 && sealedButton != null) {
            sealedButton.setText("Candado");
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

        lockDisplay = text("_ _ _", 34, true, ROSE);
        lockDisplay.setGravity(Gravity.CENTER);
        lockDisplay.setPadding(dp(14), dp(14), dp(14), dp(14));
        lockDisplay.setBackground(gradientRound(Color.WHITE, Color.rgb(255, 244, 240), ROSE, 2, 24));
        lockDisplay.setElevation(dp(6));
        LinearLayout.LayoutParams displayParams = matchWrap();
        displayParams.setMargins(0, dp(10), 0, dp(12));
        content.addView(lockDisplay, displayParams);

        GridLayout keypad = new GridLayout(this);
        keypad.setColumnCount(3);
        keypad.setPadding(dp(6), dp(6), dp(6), dp(6));
        keypad.setBackground(gradientRound(Color.WHITE, Color.rgb(246, 253, 250), Color.rgb(217, 235, 230), 1, 22));
        keypad.setElevation(dp(4));
        for (int i = 1; i <= 9; i++) addKey(keypad, String.valueOf(i));
        addKey(keypad, "borrar");
        addKey(keypad, "0");
        addKey(keypad, "ok");
        content.addView(keypad);
        setScene(content);
    }

    private void addKey(GridLayout keypad, String label) {
        Button key = "ok".equals(label) ? primaryButton(label) : secondaryButton(label);
        key.setTextSize("borrar".equals(label) ? 14 : 17);
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = dp(76);
        lp.height = dp(48);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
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
                lockDisplay.setText("intenta otra vez");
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

        LinearLayout panel = mainPanel(Color.rgb(255, 239, 232), ROSE);
        content.addView(panel, matchWrap());

        panel.addView(new BirthdayFireworksView(this), matchWrap());

        TextView title = text("Feliz cumpleaños, mi niña bonita", 28, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        DoodleMascotView frog = new DoodleMascotView(this, DoodleMascotView.FROG);
        panel.addView(frog, matchWrap());

        TextView body = text(birthdayMessage(), 18, true, INK);
        body.setGravity(Gravity.CENTER);
        body.setPadding(dp(12), dp(12), dp(12), dp(12));
        body.setBackground(gradientRound(Color.rgb(255, 252, 246), Color.rgb(255, 239, 232), GOLD, 1, 18));
        LinearLayout.LayoutParams bodyParams = matchWrap();
        bodyParams.setMargins(0, dp(8), 0, dp(8));
        panel.addView(body, bodyParams);

        TextView hint = text("Código para abrir la sorpresa", 14, true, TEAL);
        hint.setGravity(Gravity.CENTER);
        panel.addView(hint, matchWrap());

        lockDisplay = text("_ _ _", 28, true, ROSE);
        lockDisplay.setGravity(Gravity.CENTER);
        lockDisplay.setPadding(dp(12), dp(10), dp(12), dp(10));
        lockDisplay.setBackground(gradientRound(Color.WHITE, Color.rgb(255, 244, 240), ROSE, 2, 20));
        LinearLayout.LayoutParams displayParams = matchWrap();
        displayParams.setMargins(0, dp(8), 0, dp(8));
        panel.addView(lockDisplay, displayParams);

        GridLayout keypad = new GridLayout(this);
        keypad.setColumnCount(3);
        keypad.setPadding(dp(5), dp(5), dp(5), dp(5));
        keypad.setBackground(gradientRound(Color.WHITE, Color.rgb(246, 253, 250), Color.rgb(217, 235, 230), 1, 20));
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
        key.setTextSize("borrar".equals(label) ? 13 : 15);
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = dp(74);
        lp.height = dp(44);
        lp.setMargins(dp(3), dp(3), dp(3), dp(3));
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
            TextView bubble = text(line, 20, true, INK);
            bubble.setGravity(Gravity.CENTER);
            bubble.setLineSpacing(dp(4), 1.0f);
            bubble.setPadding(dp(18), dp(18), dp(18), dp(18));
            bubble.setBackground(gradientRound(Color.WHITE, Color.rgb(255, 246, 241), Color.rgb(255, 218, 205), 1, 22));
            bubble.setElevation(dp(2));
            LinearLayout.LayoutParams bubbleParams = matchWrap();
            bubbleParams.setMargins(0, dp(8), 0, dp(8));
            content.addView(bubble, bubbleParams);
        }

        LinearLayout promises = new LinearLayout(this);
        promises.setOrientation(LinearLayout.VERTICAL);
        promises.setPadding(dp(16), dp(14), dp(16), dp(14));
        promises.setBackground(gradientRound(Color.rgb(249, 254, 252), Color.WHITE, TEAL, 1, 18));
        promises.setElevation(dp(3));
        String[] smallPromises = {
                "Cuidarte bonito.",
                "Escucharte bien.",
                "Elegirte con hechos."
        };
        for (String promise : smallPromises) {
            TextView row = text(promise, 16, false, INK);
            row.setPadding(0, dp(4), 0, dp(4));
            promises.addView(row, matchWrap());
        }
        LinearLayout.LayoutParams promiseParams = matchWrap();
        promiseParams.setMargins(0, 0, 0, dp(16));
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
        content.setPadding(dp(18), dp(24), dp(18), dp(24));
        frame.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(20), dp(22), dp(20), dp(22));
        panel.setBackground(gradientRound(Color.WHITE, Color.rgb(255, 242, 236), Color.rgb(255, 218, 205), 2, 24));
        panel.setElevation(dp(7));
        content.addView(panel, matchWrap());

        TextView eyebrow = pill("pregunta final", TEAL);
        LinearLayout.LayoutParams eyebrowParams = new LinearLayout.LayoutParams(dp(156), dp(34));
        eyebrowParams.gravity = Gravity.CENTER_HORIZONTAL;
        eyebrowParams.setMargins(0, 0, 0, dp(14));
        panel.addView(eyebrow, eyebrowParams);

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.FROG);
        mascot.setOnClickListener(v -> tapSecret());
        panel.addView(mascot, matchWrap());

        TextView title = text(Content.QUESTION_TITLE, 31, true, ROSE);
        title.setGravity(Gravity.CENTER);
        title.setLineSpacing(dp(3), 1.0f);
        LinearLayout.LayoutParams titleParams = matchWrap();
        titleParams.setMargins(0, dp(4), 0, 0);
        panel.addView(title, titleParams);

        TextView subtitle = text(Content.QUESTION_SUBTITLE, 17, false, INK);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setLineSpacing(dp(4), 1.0f);
        LinearLayout.LayoutParams subtitleParams = matchWrap();
        subtitleParams.setMargins(dp(2), dp(18), dp(2), dp(22));
        panel.addView(subtitle, subtitleParams);

        TextView promise = text("De verdad y bonito.", 16, true, TEAL);
        promise.setGravity(Gravity.CENTER);
        promise.setPadding(dp(12), dp(10), dp(12), dp(10));
        promise.setBackground(gradientRound(Color.rgb(249, 254, 252), Color.WHITE, TEAL, 1, 18));
        LinearLayout.LayoutParams promiseParams = matchWrap();
        promiseParams.setMargins(0, 0, 0, dp(20));
        panel.addView(promise, promiseParams);

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        panel.addView(actions, matchWrap());

        Button yes = primaryButton("Sí, quiero");
        yes.setOnClickListener(v -> {
            feedback(true);
            progress().edit()
                    .putBoolean(KEY_YES_ANSWERED, true)
                    .putLong(KEY_YES_AT, System.currentTimeMillis())
                    .apply();
            showYes();
        });
        actions.addView(yes, buttonParams());

        noButton = secondaryButton("Aún no");
        noButton.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) moveNoButton();
            return true;
        });
        noButton.setOnClickListener(v -> moveNoButton());
        actions.addView(noButton, buttonParams());
        setContentView(frame);
    }

    private void showYes() {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(16), dp(18), dp(16), dp(16));
        panel.setBackground(gradientRound(Color.WHITE, Color.rgb(238, 250, 247), TEAL, 2, 24));
        panel.setElevation(dp(7));
        content.addView(panel, matchWrap());

        TextView badge = pill("respuesta guardada", ROSE);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(dp(178), dp(34));
        badgeParams.gravity = Gravity.CENTER_HORIZONTAL;
        badgeParams.setMargins(0, 0, 0, dp(12));
        panel.addView(badge, badgeParams);

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.FROG);
        mascot.setOnClickListener(v -> tapSecret());
        panel.addView(mascot, matchWrap());

        DoodleMascotView hearts = new DoodleMascotView(this, DoodleMascotView.HEARTS);
        panel.addView(hearts, matchWrap());

        TextView title = text(Content.YES_TITLE, 29, true, TEAL);
        title.setGravity(Gravity.CENTER);
        title.setLineSpacing(dp(3), 1.0f);
        panel.addView(title, matchWrap());

        TextView body = text(Content.YES_MESSAGE, 18, false, INK);
        body.setGravity(Gravity.CENTER);
        body.setLineSpacing(dp(5), 1.0f);
        body.setPadding(dp(12), dp(14), dp(12), dp(14));
        body.setBackground(gradientRound(Color.rgb(249, 254, 252), Color.WHITE, Color.rgb(215, 238, 232), 1, 18));
        LinearLayout.LayoutParams bodyParams = matchWrap();
        bodyParams.setMargins(0, dp(18), 0, 0);
        panel.addView(body, bodyParams);

        TextView closing = text("Cuidarnos bonito.", 16, true, ROSE);
        closing.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams closingParams = matchWrap();
        closingParams.setMargins(0, dp(16), 0, 0);
        panel.addView(closing, closingParams);

        Button replay = secondaryButton("Ver pregunta");
        replay.setOnClickListener(v -> showAnsweredQuestion());
        panel.addView(replay, wideButtonParams());
        setScene(content);
    }

    private void showTogetherHome() {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);
        long yesAt = progress().getLong(KEY_YES_AT, System.currentTimeMillis());
        int days = daysSince(yesAt);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(16), dp(18), dp(16), dp(16));
        panel.setBackground(gradientRound(Color.WHITE, Color.rgb(244, 250, 231), ROSE, 2, 24));
        panel.setElevation(dp(7));
        content.addView(panel, matchWrap());

        DoodleMascotView frog = new DoodleMascotView(this, DoodleMascotView.FROG);
        frog.setOnClickListener(v -> tapSecret());
        panel.addView(frog, matchWrap());

        TextView title = text("Alexita", 32, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        TextView counter = text(relationshipCounter(yesAt), 19, true, TEAL);
        counter.setGravity(Gravity.CENTER);
        counter.setPadding(dp(12), dp(9), dp(12), dp(9));
        counter.setBackground(gradientRound(Color.rgb(255, 252, 246), Color.rgb(239, 248, 222), TEAL, 1, 20));
        LinearLayout.LayoutParams counterParams = matchWrap();
        counterParams.setMargins(0, dp(8), 0, dp(8));
        panel.addView(counter, counterParams);

        TextView daily = text(dailyPhrase(days), 18, true, INK);
        daily.setGravity(Gravity.CENTER);
        daily.setLineSpacing(dp(5), 1.0f);
        daily.setPadding(dp(12), dp(10), dp(12), dp(10));
        daily.setBackground(gradientRound(Color.rgb(255, 252, 246), Color.rgb(255, 239, 232), Color.rgb(255, 213, 199), 1, 18));
        LinearLayout.LayoutParams dailyParams = matchWrap();
        dailyParams.setMargins(0, dp(4), 0, dp(8));
        panel.addView(daily, dailyParams);

        DoodleGardenView garden = new DoodleGardenView(this);
        garden.setGrowthDays(gardenGrowthDays());
        garden.setNight(isNightTime());
        garden.setDry(isGardenDry());
        panel.addView(garden, matchWrap());

        TextView gardenHint = text(isNightTime() ? "De noche el jardín descansa." : "De día el jardín despierta.", 14, true, TEAL);
        gardenHint.setGravity(Gravity.CENTER);
        gardenHint.setPadding(dp(10), dp(8), dp(10), dp(8));
        gardenHint.setBackground(gradientRound(Color.rgb(255, 252, 246), Color.rgb(255, 239, 232), TEAL, 1, 20));
        panel.addView(gardenHint, matchWrap());

        Button love = primaryButton("Te quiero");
        love.setOnClickListener(v -> showLovePop());
        panel.addView(love, wideButtonParams());

        LinearLayout quickRow = menuRow();
        panel.addView(quickRow, matchWrap());

        Button note = menuButton("Notita");
        note.setOnClickListener(v -> showDailyNote(days));
        quickRow.addView(note, compactButtonParams());

        Button badDay = menuButton("Mal día");
        badDay.setOnClickListener(v -> showBadDay(days));
        quickRow.addView(badDay, compactButtonParams());

        Button water = menuButton("Regar");
        water.setOnClickListener(v -> waterGarden());
        quickRow.addView(water, compactButtonParams());

        LinearLayout rowOne = menuRow();
        panel.addView(rowOne, matchWrap());

        Button dates = menuButton("Citas");
        dates.setOnClickListener(v -> showDates());
        rowOne.addView(dates, compactButtonParams());

        Button album = menuButton("Álbum");
        album.setOnClickListener(v -> showAlbum());
        rowOne.addView(album, compactButtonParams());

        Button badges = menuButton("Logros");
        badges.setOnClickListener(v -> showAchievements());
        rowOne.addView(badges, compactButtonParams());

        LinearLayout bottomRow = menuRow();
        panel.addView(bottomRow, matchWrap());

        Button question = menuButton("Pregunta");
        question.setOnClickListener(v -> showAnsweredQuestion());
        bottomRow.addView(question, compactButtonParams());

        Button settings = menuButton("Ajustes");
        settings.setOnClickListener(v -> showSettings());
        bottomRow.addView(settings, compactButtonParams());

        Button game = menuButton("Juego");
        game.setOnClickListener(v -> showCards());
        bottomRow.addView(game, compactButtonParams());

        setScene(content);
    }

    private void showLovePop() {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(20), dp(24), dp(20), dp(24));
        panel.setBackground(gradientRound(Color.WHITE, Color.rgb(255, 239, 232), ROSE, 2, 26));
        panel.setElevation(dp(3));
        content.addView(panel, matchWrap());

        DoodleMascotView hearts = new DoodleMascotView(this, DoodleMascotView.HEARTS);
        panel.addView(hearts, matchWrap());

        TextView title = text("Yo también te quiero", 28, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        TextView body = text("Hoy también te elegiría.", 18, true, INK);
        body.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams bodyParams = matchWrap();
        bodyParams.setMargins(0, dp(14), 0, dp(10));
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

        LinearLayout panel = mainPanel(Color.rgb(255, 239, 232), ROSE);
        content.addView(panel, matchWrap());

        DoodleMascotView mascot = new DoodleMascotView(this, mascotType);
        panel.addView(mascot, matchWrap());

        TextView title = text(titleText, 28, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        TextView body = text(bodyText, 18, true, INK);
        body.setGravity(Gravity.CENTER);
        body.setLineSpacing(dp(5), 1.0f);
        body.setPadding(dp(12), dp(12), dp(12), dp(12));
        body.setBackground(gradientRound(Color.rgb(255, 252, 246), Color.rgb(255, 246, 241), Color.rgb(255, 218, 205), 1, 18));
        LinearLayout.LayoutParams bodyParams = matchWrap();
        bodyParams.setMargins(0, dp(16), 0, dp(10));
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

        LinearLayout panel = mainPanel(Color.rgb(239, 248, 222), TEAL);
        content.addView(panel, matchWrap());

        DoodleMascotView mascot = new DoodleMascotView(this, mascotType);
        panel.addView(mascot, matchWrap());

        TextView title = text(titleText, 28, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        for (String item : items) {
            TextView row = text("  " + item, 16, true, INK);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(9), dp(12), dp(9));
            row.setBackground(gradientRound(Color.rgb(255, 252, 246), Color.rgb(255, 239, 232), TEAL, 1, 18));
            LinearLayout.LayoutParams rowParams = matchWrap();
            rowParams.setMargins(0, dp(5), 0, dp(3));
            panel.addView(row, rowParams);
        }

        if (footerText != null) {
            TextView footer = text(footerText, 15, true, TEAL);
            footer.setGravity(Gravity.CENTER);
            footer.setLineSpacing(dp(4), 1.0f);
            LinearLayout.LayoutParams footerParams = matchWrap();
            footerParams.setMargins(0, dp(8), 0, 0);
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
        String[] ideas = {
                "Helado y caminar sin prisa.",
                "Película con snacks.",
                "Café y platicar bonito.",
                "Cena sencilla pero especial.",
                "Tarde de fotos.",
                "Playlist para cantar.",
                "Ir por papitas y refresco.",
                "Ver el atardecer.",
                "Noche de juegos.",
                "Dibujar algo juntos.",
                "Mini picnic.",
                "Caminar y comprar algo dulce.",
                "Ir por elotes o esquites.",
                "Hacer una cartita juntos.",
                "Ver una serie con cobijita.",
                "Comprar pulseritas.",
                "Hacer una mini sesión de fotos.",
                "Ir a una plaza y escoger postre.",
                "Cocinar algo fácil.",
                "Noche de preguntas bonitas.",
                "Salir por frappes.",
                "Hacer un dibujo de los dos.",
                "Ir por flores.",
                "Ver memes y reirnos.",
                "Caminar escuchando música.",
                "Comprar gomitas y platicar.",
                "Tarde de juegos de mesa.",
                "Ir por pizza.",
                "Hacer una playlist nueva.",
                "Plan casero: película, snack y abrazos.",
                "Ir a ver luces en la noche."
        };
        showRandomDate(ideas[random.nextInt(ideas.length)]);
    }

    private void showRandomDate(String idea) {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = mainPanel(Color.rgb(239, 248, 222), TEAL);
        content.addView(panel, matchWrap());

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.FLOWERS);
        panel.addView(mascot, matchWrap());

        TextView title = text("Cita aleatoria", 28, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        TextView result = text(idea, 21, true, INK);
        result.setGravity(Gravity.CENTER);
        result.setPadding(dp(14), dp(16), dp(14), dp(16));
        result.setBackground(gradientRound(Color.rgb(255, 252, 246), Color.rgb(255, 239, 232), TEAL, 2, 22));
        LinearLayout.LayoutParams resultParams = matchWrap();
        resultParams.setMargins(0, dp(10), 0, dp(2));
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
        showListScreen("Cofre bonito", chestItems(), DoodleMascotView.LOCK, footer, secretFound ? "Ver secreto" : "Ver pregunta", secretFound ? this::showSecret : this::showAnsweredQuestion);
    }

    private void showPlaylist() {
        String[] songs = {
                "Hoy toca cantar bajito.",
                "Hoy toca bailar tantito.",
                "Hoy toca una cancion tranquila.",
                "Hoy toca una cancion alegre.",
                "Hoy toca una que de risa.",
                "Hoy toca una para caminar.",
                "Hoy toca una para pensar bonito."
        };
        int today = daysSince(0);
        showListScreen("Playlist", dailyDanceItems(today), DoodleMascotView.BIRD, "Pista del día: " + pickDaily(songs, today), "Volver a bailar", this::showPlaylist);
    }

    private void showAlbum() {
        int days = daysSince(progress().getLong(KEY_YES_AT, System.currentTimeMillis()));
        String[] moments = {
                "Día del sí",
                "Primer detalle",
                "Nuestra cita pendiente",
                "Nuestro lugar",
                "Crecimiento del jardín: " + gardenGrowthLabel(),
                isNightTime() ? "Flores cerradas por la noche" : "Flores abiertas por el día"
        };
        showListScreen("Álbum futuro", moments, DoodleMascotView.STARS, "Espacio listo para seguir guardando momentos.", "Regar jardín", this::waterGarden);
    }

    private void showAchievements() {
        showListScreen("Logros", achievementItems(), DoodleMascotView.HEARTS, "Progreso guardado en este telefono.", "Repetir juego", this::showCards);
    }

    private void waterGarden() {
        int today = daysSince(0);
        int lastWatered = progress().getInt(KEY_GARDEN_WATERED_DAY, -1);
        int days = daysSince(progress().getLong(KEY_YES_AT, System.currentTimeMillis()));

        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = mainPanel(isNightTime() ? Color.rgb(232, 241, 250) : Color.rgb(239, 248, 222), TEAL);
        content.addView(panel, matchWrap());

        TextView title = text("Regar jardín", 28, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        DoodleGardenView garden = new DoodleGardenView(this);
        garden.setGrowthDays(gardenGrowthDays());
        garden.setNight(isNightTime());
        garden.setDry(isGardenDry());
        garden.setClickable(true);
        LinearLayout.LayoutParams gardenParams = matchWrap();
        gardenParams.setMargins(0, dp(8), 0, dp(4));
        panel.addView(garden, gardenParams);

        TextView status = text(gardenStatusText(lastWatered, today), 16, true, INK);
        status.setGravity(Gravity.CENTER);
        status.setLineSpacing(dp(4), 1.0f);
        LinearLayout.LayoutParams statusParams = matchWrap();
        statusParams.setMargins(0, dp(8), 0, dp(4));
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
                garden.setGrowthDays(gardenGrowthDays());
            }
            garden.setDry(false);
            garden.water();
            status.setText(firstWaterToday ? "Listo. Hoy creció un poquito más." : "Un poquito más de agua para que siga feliz.");
            water.setText("Regado por hoy");
            feedback(true);
        });
        panel.addView(water, wideButtonParams());

        garden.setOnClickListener(v -> water.performClick());

        Button back = secondaryButton("Volver");
        back.setOnClickListener(v -> showTogetherHome());
        panel.addView(back, wideButtonParams());

        setScene(content);
    }

    private String gardenStatusText(int lastWatered, int today) {
        if (lastWatered == today) {
            return isNightTime() ? "Ya lo regaste hoy. De noche las hojitas se cierran." : "Ya lo regaste hoy. De día las hojitas se abren.";
        }
        if (lastWatered < 0) {
            return "Toca la regadora para darle su primer riego.";
        }
        if (today - lastWatered > 1) {
            return "Le falta agua. Algunas flores se están secando.";
        }
        return "Hoy todavía necesita agua.";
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
            stageName = "botón";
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
        content.setPadding(dp(18), dp(24), dp(18), dp(24));
        frame.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout panel = mainPanel(Color.rgb(255, 242, 236), ROSE);
        content.addView(panel, matchWrap());

        TextView badge = pill("ya respondida", TEAL);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(dp(160), dp(34));
        badgeParams.gravity = Gravity.CENTER_HORIZONTAL;
        badgeParams.setMargins(0, 0, 0, dp(14));
        panel.addView(badge, badgeParams);

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.FROG);
        panel.addView(mascot, matchWrap());

        TextView title = text(Content.QUESTION_TITLE, 31, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        TextView answer = text("Respondiste: Sí, quiero.", 20, true, TEAL);
        answer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams answerParams = matchWrap();
        answerParams.setMargins(0, dp(16), 0, dp(12));
        panel.addView(answer, answerParams);

        Button next = primaryButton("Siguiente >");
        next.setOnClickListener(v -> showTogetherHome());
        panel.addView(next, wideButtonParams());

        setContentView(frame);
    }

    private LinearLayout mainPanel(int wash, int stroke) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(16), dp(18), dp(16), dp(16));
        panel.setBackground(gradientRound(Color.WHITE, wash, stroke, 2, 26));
        panel.setElevation(dp(6));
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
        panel.setPadding(dp(16), dp(18), dp(16), dp(16));
        panel.setBackground(gradientRound(Color.WHITE, Color.rgb(255, 239, 232), ROSE, 2, 26));
        panel.setElevation(dp(3));
        content.addView(panel, matchWrap());

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.FROG);
        panel.addView(mascot, matchWrap());

        TextView title = text("Mensaje secreto", 28, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        TextView body = text("Me gustas más de lo que esta app alcanza a decir.", 18, true, INK);
        body.setGravity(Gravity.CENTER);
        body.setLineSpacing(dp(5), 1.0f);
        LinearLayout.LayoutParams bodyParams = matchWrap();
        bodyParams.setMargins(0, dp(16), 0, dp(12));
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
        long elapsed = Math.max(0, System.currentTimeMillis() - startMillis);
        return (int) (elapsed / (24L * 60L * 60L * 1000L));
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

        if (today.before(start)) return "Día 1 de nosotros";

        int totalDays = (int) ((today.getTimeInMillis() - start.getTimeInMillis()) / (24L * 60L * 60L * 1000L));
        int years = today.get(Calendar.YEAR) - start.get(Calendar.YEAR);
        int months = today.get(Calendar.MONTH) - start.get(Calendar.MONTH);
        int days = today.get(Calendar.DAY_OF_MONTH) - start.get(Calendar.DAY_OF_MONTH);

        if (days < 0) {
            Calendar previousMonth = (Calendar) today.clone();
            previousMonth.add(Calendar.MONTH, -1);
            days += previousMonth.getActualMaximum(Calendar.DAY_OF_MONTH);
            months--;
        }
        if (months < 0) {
            months += 12;
            years--;
        }

        if (years == 0 && months == 0) {
            return totalDays == 0 ? "Día 1 de nosotros" : "Días juntos: " + (totalDays + 1);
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
        if (count == 0) return "Día 1 de nosotros";
        if (count == 1) return parts[0];
        if (count == 2) return parts[0] + " y " + parts[1];
        return parts[0] + ", " + parts[1] + " y " + parts[2];
    }

    private String durationPart(int value, String singular, String plural) {
        return value + " " + (value == 1 ? singular : plural);
    }

    private String dailyPhrase(int days) {
        String[] phrases = {
                "Hoy también te elegiría.",
                "Me gusta estar contigo, Alexita.",
                "Gracias por estar conmigo, Alexita.",
                "Tu sonrisa sigue siendo mi pista favorita.",
                "Cuidarte bonito es mi plan.",
                "Qué lindo coincidir contigo.",
                "Nuestro jardín sigue creciendo."
        };
        return phrases[Math.abs(days) % phrases.length];
    }

    private void showDailyNote(int days) {
        showSimpleDoodle("Notita de hoy", dailyNote(daysSince(0)), DoodleMascotView.ENVELOPE);
    }

    private String dailyNote(int day) {
        String[] notes = {
                "Me gusta estar contigo, Alexita.",
                "Tu risa me gana.",
                "Que bonito tenerte, Alexita.",
                "Te pienso con cariño.",
                "Eres mi parte favorita.",
                "Gracias por decir que sí.",
                "Nuestro jardín va creciendo.",
                "Hoy también quiero cuidarte bonito.",
                "Me gusta tu forma de hacer especial lo simple."
        };
        return pickDaily(notes, day);
    }

    private void showBadDay(int days) {
        showListScreen("Para un mal día", dailyComfortItems(daysSince(0)), DoodleMascotView.FROG, null, null, null);
    }

    private String[] dailyComfortItems(int day) {
        String[] starts = {
                "Respira. No tienes que poder con todo sola.",
                "Hoy vamos poquito a poquito.",
                "Si el día pesa, yo me quedo cerquita.",
                "No estas sola, Alexita.",
                "Primero calma, luego lo demas.",
                "Te abrazo con paciencia.",
                "Hoy también eres suficiente."
        };
        return new String[]{pickDaily(starts, day)};
    }

    private String[] dailyDanceItems(int day) {
        return new String[]{
                dailyDanceMove(day),
                "El pajarito canta: la la la.",
                "Dedicada para Alexita.",
                "Mañana toca otro ritmo."
        };
    }

    private String dailyDanceMove(int day) {
        String[] moves = {
                "pasito feliz",
                "vuelta chiquita",
                "palmas suaves",
                "bailecito tímido",
                "cantadita bonita",
                "saltito de alegría",
                "corazón al ritmo"
        };
        return pickDaily(moves, day);
    }

    private String pickDaily(String[] items, int day) {
        return items[Math.abs(day) % items.length];
    }

    private String[] chestItems() {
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

    private void showSettings() {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = mainPanel(Color.rgb(255, 239, 232), TEAL);
        content.addView(panel, matchWrap());

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.LOCK);
        panel.addView(mascot, matchWrap());

        TextView title = text("Ajustes", 32, true, ROSE);
        title.setGravity(Gravity.CENTER);
        panel.addView(title, matchWrap());

        boolean soundOn = progress().getBoolean(KEY_SOUND, true);
        Button sound = secondaryButton(soundOn ? "Sonido: sí" : "Sonido: no");
        sound.setOnClickListener(v -> {
            progress().edit().putBoolean(KEY_SOUND, !progress().getBoolean(KEY_SOUND, true)).apply();
            showSettings();
        });
        panel.addView(sound, wideButtonParams());

        boolean vibrationOn = progress().getBoolean(KEY_VIBRATION, true);
        Button vibration = secondaryButton(vibrationOn ? "Vibración: sí" : "Vibración: no");
        vibration.setOnClickListener(v -> {
            progress().edit().putBoolean(KEY_VIBRATION, !progress().getBoolean(KEY_VIBRATION, true)).apply();
            showSettings();
        });
        panel.addView(vibration, wideButtonParams());

        Button restart = secondaryButton("Reiniciar juego");
        restart.setOnClickListener(v -> confirmRestartFirst());
        panel.addView(restart, wideButtonParams());

        Button back = primaryButton("Volver");
        back.setOnClickListener(v -> showTogetherHome());
        panel.addView(back, wideButtonParams());
        setScene(content);
    }

    private void confirmRestartFirst() {
        new AlertDialog.Builder(this)
                .setTitle("¿Estás segura?")
                .setMessage("Se va a borrar el progreso del juego.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Sí", (dialog, which) -> confirmRestartSecond())
                .show();
    }

    private void confirmRestartSecond() {
        new AlertDialog.Builder(this)
                .setTitle("Última confirmación")
                .setMessage("¿Segura, segura? Esta acción no se puede deshacer.")
                .setNegativeButton("No borrar", null)
                .setPositiveButton("Sí, reiniciar", (dialog, which) -> {
                    progress().edit().clear().apply();
                    showIntro();
                })
                .show();
    }

    private void showReward(String titleText, String buttonText, Runnable nextScreen) {
        LinearLayout content = baseContent();
        content.setGravity(Gravity.CENTER);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(20), dp(24), dp(20), dp(24));
        panel.setBackground(gradientRound(Color.WHITE, Color.rgb(239, 248, 222), TEAL, 2, 26));
        panel.setElevation(dp(3));
        content.addView(panel, matchWrap());

        DoodleMascotView mascot = new DoodleMascotView(this, DoodleMascotView.HEARTS);
        panel.addView(mascot, matchWrap());

        TextView title = text(titleText, 34, true, ROSE);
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
        header.setPadding(dp(12), dp(12), dp(12), dp(10));
        header.setBackground(gradientRound(Color.WHITE, Color.rgb(255, 245, 240), Color.rgb(255, 216, 205), 1, 22));
        header.setElevation(dp(4));
        LinearLayout.LayoutParams headerParams = matchWrap();
        headerParams.setMargins(0, 0, 0, dp(14));
        content.addView(header, headerParams);

        if (eyebrowText.length() > 0) {
            TextView eyebrow = pill(eyebrowText, TEAL);
            LinearLayout.LayoutParams eyebrowParams = new LinearLayout.LayoutParams(dp(148), dp(34));
            eyebrowParams.gravity = Gravity.CENTER_HORIZONTAL;
            eyebrowParams.setMargins(0, 0, 0, dp(10));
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
        mascotParams.setMargins(0, 0, 0, dp(4));
        header.addView(mascot, mascotParams);

        TextView title = text(titleText, 25, true, ROSE);
        title.setGravity(Gravity.CENTER);
        header.addView(title, matchWrap());

        TextView subtitle = text(subtitleText, 14, false, INK);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setLineSpacing(dp(4), 1.0f);
        LinearLayout.LayoutParams subParams = matchWrap();
        subParams.setMargins(dp(2), dp(10), dp(2), dp(12));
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
        panel.setPadding(dp(12), dp(10), dp(12), dp(10));
        panel.setBackground(gradientRound(Color.WHITE, Color.rgb(255, 247, 243), Color.rgb(255, 218, 205), 1, 20));
        panel.setElevation(dp(3));
        LinearLayout.LayoutParams params = matchWrap();
        params.setMargins(0, dp(10), 0, dp(6));
        panel.setLayoutParams(params);

        String[] labels = {"Tarjetas", "Memoria", "Ruleta", "Luces", "Candado"};
        for (int i = 0; i < labels.length; i++) {
            TextView row = text("0" + (i + 1) + "  " + labels[i], 13, true, INK);
            row.setPadding(dp(7), dp(5), dp(7), dp(5));
            if (i % 2 == 0) row.setBackground(round(Color.rgb(255, 250, 247), Color.TRANSPARENT, 0, 12));
            panel.addView(row, matchWrap());
        }
        return panel;
    }

    private FrameLayout baseFrame() {
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(PAPER);
        frame.addView(new FloatingHeartsView(this), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return frame;
    }

    private LinearLayout baseContent() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(12), dp(12), dp(12), dp(14));
        return content;
    }

    private void setScene(LinearLayout content) {
        FrameLayout frame = baseFrame();
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(content, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        frame.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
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
        button.setTextSize(12);
        button.setMinHeight(dp(38));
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
        row.setPadding(0, dp(2), 0, 0);
        return row;
    }

    private LinearLayout.LayoutParams compactButtonParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(38), 1f);
        params.setMargins(dp(2), dp(2), dp(2), dp(2));
        return params;
    }

    private GradientDrawable round(int fill, int stroke, int strokeDp, int radiusDp) {
        return ui.round(fill, stroke, strokeDp, radiusDp);
    }

    private Drawable gradientRound(int start, int end, int stroke, int strokeDp, int radiusDp) {
        return ui.gradientRound(start, end, stroke, strokeDp, radiusDp);
    }

    private void moveNoButton() {
        if (noButton == null) return;
        feedback(false);
        float dx = random.nextInt(dp(160)) - dp(80);
        float dy = random.nextInt(dp(120)) - dp(60);
        noButton.animate().translationX(dx).translationY(dy).setDuration(220).start();
    }

    private void feedback(boolean success) {
        if (tone != null && progress().getBoolean(KEY_SOUND, true)) {
            tone.startTone(success ? ToneGenerator.TONE_PROP_ACK : ToneGenerator.TONE_PROP_BEEP, success ? 110 : 55);
        }
        if (!progress().getBoolean(KEY_VIBRATION, true)) return;
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator == null) return;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(success ? 55 : 25, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(success ? 55 : 25);
        }
    }

    private int dp(int value) {
        return ui.dp(value);
    }

    private int percent(int base, int value) {
        return ui.percent(base, value);
    }
}
