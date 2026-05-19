package com.example.projectandroid.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = UberWhite,
    secondary = UberYellow,
    tertiary = UberGray,
    background = UberBlack,
    surface = UberBlack,
    onPrimary = UberBlack,
    onSecondary = UberBlack,
    onBackground = UberWhite,
    onSurface = UberWhite
)

private val LightColorScheme = lightColorScheme(
    primary = UberBlack,
    secondary = UberYellow,
    tertiary = UberGray,
    background = UberWhite,
    surface = UberWhite,
    onPrimary = UberWhite,
    onSecondary = UberBlack,
    onBackground = UberBlack,
    onSurface = UberBlack
)

@Composable
fun ProjectAndroidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
