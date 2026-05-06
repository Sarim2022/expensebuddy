package com.example.moneybud.ui

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** Uses dark status-bar icons (for light toolbars) while this composable is in the hierarchy. */
@Composable
fun LightStatusBarIconsWhileShown() {
    val view = LocalView.current
    DisposableEffect(Unit) {
        val activity = view.context as? Activity
        if (activity != null && !view.isInEditMode) {
            val controller = WindowCompat.getInsetsController(activity.window, view)
            val previous = controller.isAppearanceLightStatusBars
            controller.isAppearanceLightStatusBars = true
            onDispose { controller.isAppearanceLightStatusBars = previous }
        } else {
            onDispose { }
        }
    }
}
