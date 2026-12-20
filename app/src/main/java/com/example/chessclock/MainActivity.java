package com.example.chessclock;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final String KEY_CLOCK = "clock";
    private static final long TICK_MS = 50;

    private static final float CLICK_VOLUME = 0.3f;
    private static final float ALARM_VOLUME = 0.8f;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (clock.update(now())) {
                onTimeOut();
            }
            render();
            if (clock.state() == ChessClock.State.RUNNING) {
                handler.postDelayed(this, TICK_MS);
            }
        }
    };

    private ChessClock clock;
    private Settings settings;

    private TextView[] clockViews;
    private Button pauseButton;
    private Button resetButton;
    private Button settingsButton;

    private SoundPool soundPool;
    private int clickSound;
    private int alarmSound;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        Insets.padForSystemBars(findViewById(R.id.root));

        clockViews = new TextView[] {
            findViewById(R.id.clock_left), findViewById(R.id.clock_right)
        };
        pauseButton = findViewById(R.id.pause);
        resetButton = findViewById(R.id.reset);
        settingsButton = findViewById(R.id.settings);

        setUpClockTouch(clockViews[ChessClock.LEFT], ChessClock.LEFT);
        setUpClockTouch(clockViews[ChessClock.RIGHT], ChessClock.RIGHT);

        pauseButton.setOnClickListener(v -> onPauseButton());

        resetButton.setOnClickListener(v -> onResetButton());

        settingsButton.setOnClickListener(
            v -> startActivity(new Intent(this, SettingsActivity.class))
        );

        soundPool = new SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(
                new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build();
        clickSound = soundPool.load(this, R.raw.click, 1);
        alarmSound = soundPool.load(this, R.raw.alarm, 1);

        long[] saved = savedInstanceState == null ? null : savedInstanceState.getLongArray(KEY_CLOCK);
        settings = Settings.load(this);
        clock = saved != null ? ChessClock.restore(saved) : settings.newClock();
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemBars();
        settings = Settings.load(this);
        // A game that has not started picks up new settings.
        if (clock.state() == ChessClock.State.READY) {
            clock = settings.newClock();
        }
        render();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Leaving the app (call, home button) pauses the game.
        clock.pause(now());
        handler.removeCallbacks(ticker);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLongArray(KEY_CLOCK, clock.save());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        soundPool.release();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setUpClockTouch(View view, int player) {
        // React on finger down, not on release: a chess clock must respond instantly.
        view.setOnTouchListener((v, event) -> {
            if (event.getActionMasked() != MotionEvent.ACTION_DOWN) {
                return true;
            }
            ChessClock.State before = clock.state();
            if (clock.tap(player, now())) {
                if (settings.soundOn) {
                    soundPool.play(clickSound, CLICK_VOLUME, CLICK_VOLUME, 1, 0, 1f);
                }
                startTicking();
            } else {
                checkTimeOut(before);
            }
            return true;
        });
    }

    private void onPauseButton() {
        switch (clock.state()) {
            case RUNNING:
                clock.pause(now());
                handler.removeCallbacks(ticker);
                checkTimeOut(ChessClock.State.RUNNING);
                break;
            case PAUSED:
                clock.resume(now());
                startTicking();
                break;
            default:
                break;
        }
        render();
    }

    private void onResetButton() {
        new AlertDialog.Builder(this)
            .setMessage(R.string.reset_confirm)
            .setPositiveButton(R.string.reset, (dialog, which) -> {
                clock = settings.newClock();
                render();
            })
            .setNegativeButton(R.string.keep_playing, null)
            .setOnDismissListener(dialog -> hideSystemBars())
            .show();
    }

    /** 
     * The flag can also fall inside tap() or pause(), not only in the ticker. 
     */
    private void checkTimeOut(ChessClock.State before) {
        if (before == ChessClock.State.RUNNING && clock.state() == ChessClock.State.FINISHED) {
            handler.removeCallbacks(ticker);
            onTimeOut();
            render();
        }
    }

    private void startTicking() {
        handler.removeCallbacks(ticker);
        handler.post(ticker);
    }

    private void onTimeOut() {
        if (settings.soundOn) {
            soundPool.play(alarmSound, ALARM_VOLUME, ALARM_VOLUME, 1, 0, 1f);
        }
        Vibrator vibrator = vibrator();
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createWaveform(new long[] {0, 400, 200, 400, 200, 600}, -1));
        }
    }

    private void render() {
        long now = now();
        ChessClock.State state = clock.state();
        for (int p = ChessClock.LEFT; p <= ChessClock.RIGHT; p++) {
            TextView view = clockViews[p];
            view.setText(ChessClock.format(clock.remaining(p, now)));
            int background;
            if (clock.flagged() == p) {
                background = R.color.clock_flagged;
            } else if (state == ChessClock.State.RUNNING && clock.active() == p) {
                background = R.color.clock_active;
            } else {
                background = R.color.clock_idle;
            }
            view.setBackgroundResource(background);
            view.setTextColor(getColor(clock.active() == p && state == ChessClock.State.RUNNING
                    ? R.color.clock_active_text : R.color.clock_idle_text));
        }

        switch (state) {
            case READY:
                pauseButton.setText(R.string.pause);
                pauseButton.setEnabled(false);
                resetButton.setEnabled(false);
                settingsButton.setEnabled(true);
                break;
            case RUNNING:
                pauseButton.setText(R.string.pause);
                pauseButton.setEnabled(true);
                resetButton.setEnabled(false);
                settingsButton.setEnabled(false);
                break;
            case PAUSED:
                pauseButton.setText(R.string.resume);
                pauseButton.setEnabled(true);
                resetButton.setEnabled(true);
                settingsButton.setEnabled(false);
                break;
            case FINISHED:
                pauseButton.setText(R.string.pause);
                pauseButton.setEnabled(false);
                resetButton.setEnabled(true);
                settingsButton.setEnabled(false);
                break;
        }
    }

    private void hideSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.systemBars());
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            hideSystemBarsLegacy();
        }
    }

    @SuppressWarnings("deprecation")
    private void hideSystemBarsLegacy() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }

    @SuppressWarnings("deprecation")
    private Vibrator vibrator() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager manager = (VibratorManager) getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            return manager == null ? null : manager.getDefaultVibrator();
        }
        return (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
    }

    private static long now() {
        return SystemClock.elapsedRealtime();
    }

}
