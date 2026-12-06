package com.example.travelplannerapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Основные цвета приложения
object FitnessColors {
    val Background = Color(0xFF000000)
    val Surface = Color(0xFF1C1C1E)
    val SurfaceElevated = Color(0xFF2C2C2E)

    val Pink = Color(0xFFFF2D55)
    val Green = Color(0xFFB8F500)
    val Cyan = Color(0xFF32D7F3)
    val Orange = Color(0xFFFF9F0A)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFF98989D)
}

private val FitnessColorScheme = darkColorScheme(
    primary = FitnessColors.Pink,
    onPrimary = Color.White,

    secondary = FitnessColors.Green,
    onSecondary = Color.Black,

    tertiary = FitnessColors.Cyan,
    onTertiary = Color.Black,

    background = FitnessColors.Background,
    onBackground = FitnessColors.TextPrimary,

    surface = FitnessColors.Surface,
    onSurface = FitnessColors.TextPrimary,

    surfaceVariant = FitnessColors.SurfaceElevated,
    onSurfaceVariant = FitnessColors.TextSecondary,

    error = FitnessColors.Orange
)

@Composable
fun TravelPlannerAppTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FitnessColorScheme,
        typography = Typography,
        content = content
    )
}