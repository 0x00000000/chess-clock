package com.example.chessclock;

import android.os.Build;
import android.view.View;
import android.view.WindowInsets;

/**
 * Keeps content out from under system bars and the camera cutout
 * (apps draw edge-to-edge since Android 15).
 */
final class Insets {

    private Insets() {}

    static void padForSystemBars(View root) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return; // Older versions do not draw the app under the system bars.
        }
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            android.graphics.Insets i = insets.getInsets(
                WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
            );
            v.setPadding(i.left, i.top, i.right, i.bottom);
            return insets;
        });
    }
}
