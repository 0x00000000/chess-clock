package com.example.chessclock;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Game settings, stored in SharedPreferences.
 * Times are in seconds.
 */
final class Settings {

    private static final String FILE = "settings";
    private static final String LEFT_TIME = "left_time";
    private static final String LEFT_INCREMENT = "left_increment";
    private static final String RIGHT_TIME = "right_time";
    private static final String RIGHT_INCREMENT = "right_increment";
    private static final String SOUND_ON = "sound_on";

    private static final int DEFAULT_TIME = 300;
    private static final int DEFAULT_INCREMENT = 3;
    private static final boolean DEFAULT_SOUND_ON = true;

    int leftTime;
    int leftIncrement;
    int rightTime;
    int rightIncrement;
    boolean soundOn;

    static Settings load(Context context) {
        SharedPreferences p = prefs(context);
        Settings settings = new Settings();
        settings.leftTime = p.getInt(LEFT_TIME, DEFAULT_TIME);
        settings.leftIncrement = p.getInt(LEFT_INCREMENT, DEFAULT_INCREMENT);
        settings.rightTime = p.getInt(RIGHT_TIME, DEFAULT_TIME);
        settings.rightIncrement = p.getInt(RIGHT_INCREMENT, DEFAULT_INCREMENT);
        settings.soundOn = p.getBoolean(SOUND_ON, DEFAULT_SOUND_ON);
        return settings;
    }

    void save(Context context) {
        prefs(context).edit()
            .putInt(LEFT_TIME, leftTime)
            .putInt(LEFT_INCREMENT, leftIncrement)
            .putInt(RIGHT_TIME, rightTime)
            .putInt(RIGHT_INCREMENT, rightIncrement)
            .putBoolean(SOUND_ON, soundOn)
            .apply();
    }

    ChessClock newClock() {
        return new ChessClock(leftTime * 1000L, leftIncrement * 1000L,
            rightTime * 1000L, rightIncrement * 1000L);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }
}
