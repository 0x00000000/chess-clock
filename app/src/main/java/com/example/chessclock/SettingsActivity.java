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

    private EditText leftTimeEdit;
    private EditText leftIncrementEdit;
    private EditText rightTimeEdit;
    private EditText rightIncrementEdit;
    private Switch soundOnSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        Insets.padForSystemBars(findViewById(R.id.root));

        leftTimeEdit = findViewById(R.id.left_time);
        leftIncrementEdit = findViewById(R.id.left_increment);
        rightTimeEdit = findViewById(R.id.right_time);
        rightIncrementEdit = findViewById(R.id.right_increment);
        soundOnSwitch = findViewById(R.id.sound_on);

        if (savedInstanceState == null) {
            Settings s = Settings.load(this);
            leftTimeEdit.setText(String.valueOf(toMinutes(s.leftTime)));
            leftIncrementEdit.setText(String.valueOf(s.leftIncrement));
            rightTimeEdit.setText(String.valueOf(toMinutes(s.rightTime)));
            rightIncrementEdit.setText(String.valueOf(s.rightIncrement));
            soundOnSwitch.setChecked(s.soundOn);
        }

        findViewById(R.id.save).setOnClickListener(v -> save());
        findViewById(R.id.cancel).setOnClickListener(v -> finish());
    }

    private void save() {
        Integer leftTime = read(leftTimeEdit, 1, MAX_TIME_MINUTES);
        Integer leftIncrement = read(leftIncrementEdit, 0, MAX_INCREMENT);
        Integer rightTime = read(rightTimeEdit, 1, MAX_TIME_MINUTES);
        Integer rightIncrement = read(rightIncrementEdit, 0, MAX_INCREMENT);
        if (
            leftTime == null
            || leftIncrement == null
            || rightTime == null
            || rightIncrement == null
        ) {
            return;
        }
        Settings s = new Settings();
        s.leftTime = toSeconds(leftTime);
        s.leftIncrement = leftIncrement;
        s.rightTime = toSeconds(rightTime);
        s.rightIncrement = rightIncrement;
        s.soundOn = soundOnSwitch.isChecked();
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
