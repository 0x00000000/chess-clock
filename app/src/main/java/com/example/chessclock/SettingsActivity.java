package com.example.chessclock;

import android.app.Activity;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Switch;

public class SettingsActivity extends Activity {

    /**
     * Times are entered in minutes but stored in seconds.
     */
    private static final int MAX_TIME_MINUTES = 600;
    private static final int MAX_INCREMENT = 60;

    private EditText leftTime;
    private EditText leftIncrement;
    private EditText rightTime;
    private EditText rightIncrement;
    private Switch soundOn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        Insets.padForSystemBars(findViewById(R.id.root));

        leftTime = findViewById(R.id.left_time);
        leftIncrement = findViewById(R.id.left_increment);
        rightTime = findViewById(R.id.right_time);
        rightIncrement = findViewById(R.id.right_increment);
        soundOn = findViewById(R.id.sound_on);

        if (savedInstanceState == null) {
            Settings s = Settings.load(this);
            leftTime.setText(String.valueOf(toMinutes(s.leftTime)));
            leftIncrement.setText(String.valueOf(s.leftIncrement));
            rightTime.setText(String.valueOf(toMinutes(s.rightTime)));
            rightIncrement.setText(String.valueOf(s.rightIncrement));
            soundOn.setChecked(s.soundOn);
        }

        findViewById(R.id.save).setOnClickListener(v -> save());
        findViewById(R.id.cancel).setOnClickListener(v -> finish());
    }

    private void save() {
        Integer lt = read(leftTime, 1, MAX_TIME_MINUTES);
        Integer li = read(leftIncrement, 0, MAX_INCREMENT);
        Integer rt = read(rightTime, 1, MAX_TIME_MINUTES);
        Integer ri = read(rightIncrement, 0, MAX_INCREMENT);
        if (lt == null || li == null || rt == null || ri == null) {
            return;
        }
        Settings s = new Settings();
        s.leftTime = toSeconds(lt);
        s.leftIncrement = li;
        s.rightTime = toSeconds(rt);
        s.rightIncrement = ri;
        s.soundOn = soundOn.isChecked();
        s.save(this);
        finish();
    }

    private static int toMinutes(int seconds) {
        return (int) Math.ceil(seconds / 60.0);
    }

    private static int toSeconds(int minutes) {
        return minutes * 60;
    }

    /**
     * Returns the field's value, or null after showing an error on the field.
     */
    private Integer read(EditText field, int min, int max) {
        int value;
        try {
            value = Integer.parseInt(field.getText().toString().trim());
        } catch (NumberFormatException e) {
            value = -1;
        }
        if (value < min || value > max) {
            field.setError(getString(R.string.error_range, min, max));
            field.requestFocus();
            return null;
        }
        return value;
    }
}
