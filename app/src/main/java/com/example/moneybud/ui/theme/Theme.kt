package com.example.moneybud.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import com.example.moneybud.R

@Composable
fun MoneybudTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val primary = colorResource(R.color.primary_blue)
    val brand = colorResource(R.color.brand_orange)
    val background = colorResource(R.color.screen_background)
    val surface = colorResource(R.color.surface_white)
    val textPrimary = colorResource(R.color.text_primary)

    val staticLight = lightColorScheme(
        primary = primary,
        onPrimary = colorResource(R.color.white),
        secondary = brand,
        onSecondary = colorResource(R.color.white),
        tertiary = colorResource(R.color.borrowed_icon),
        background = background,
        surface = surface,
        onBackground = textPrimary,
        onSurface = textPrimary
    )

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> darkColorScheme(
            primary = primary,
            onPrimary = colorResource(R.color.white),
            secondary = brand,
            background = textPrimary,
            surface = textPrimary,
            onBackground = colorResource(R.color.white),
            onSurface = colorResource(R.color.white)
        )
        else -> staticLight
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
