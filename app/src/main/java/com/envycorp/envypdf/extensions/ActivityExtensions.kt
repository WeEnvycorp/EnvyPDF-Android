package com.envycorp.envypdf.extensions

import android.app.Activity
import androidx.core.view.WindowCompat

/**
 * Draws the app behind the system status and navigation bars.
 */
fun Activity.enableEdgeToEdgeSimple() {
    WindowCompat.setDecorFitsSystemWindows(window, false)
}
