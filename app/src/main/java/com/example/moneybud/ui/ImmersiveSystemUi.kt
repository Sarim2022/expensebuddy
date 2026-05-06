package com.example.moneybud.ui

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Hides the status bar (clock, battery, etc.) while this composable is on screen.
 * Restores it when the composable leaves the composition.
 */
@Composable
fun HideStatusBarWhileShown() {
    val view = LocalView.current
    DisposableEffect(Unit) {
        val activity = view.context as? Activity
        if (activity != null && !view.isInEditMode) {
            val window = activity.window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            onDispose {
                controller.show(WindowInsetsCompat.Type.statusBars())
            }
        } else {
            onDispose { }
        }
    }
}
