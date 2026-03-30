package com.example.week11.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = NightGold,
    secondary = FieldGreen,
    tertiary = GoalGold,
    background = NightPitch,
    surface = NightField,
    onPrimary = MidnightNavy,
    onSecondary = Color.White,
    onTertiary = MidnightNavy,
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = NightFog,
    outline = NightFog,
)

private val LightColorScheme = lightColorScheme(
    primary = PitchGreen,
    secondary = FieldGreen,
    tertiary = GoalGold,
    background = CloudWhite,
    surface = SurfaceWhite,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = MidnightNavy,
    onBackground = MidnightNavy,
    onSurface = MidnightNavy,
    onSurfaceVariant = Color(0xFF53655C),
    outline = OutlineGreen,
)

@Composable
fun Week11Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
