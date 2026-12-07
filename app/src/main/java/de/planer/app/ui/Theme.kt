package de.planer.app.ui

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

private val Light = lightColorScheme(
    primary = Color(0xFF2E7D6B),
    secondary = Color(0xFFB8860B),
    tertiary = Color(0xFFC2185B),
)
private val Dark = darkColorScheme(
    primary = Color(0xFF7FD3BD),
    secondary = Color(0xFFF4B942),
    tertiary = Color(0xFFF48FB1),
)

@Composable
fun PlanerTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val colors = when {
        Build.VERSION.SDK_INT >= 31 && dark -> dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= 31 -> dynamicLightColorScheme(context)
        dark -> Dark
        else -> Light
    }
    MaterialTheme(colorScheme = colors, content = content)
}

/** Farbe für Feiertage und Sonntage im Kalender. */
val HolidayRed = Color(0xFFD32F2F)
