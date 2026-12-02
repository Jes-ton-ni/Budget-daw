package com.seatech.mybudgettracker.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object AppColors {
    val PesoWiseGreen = Color(0xFF087F5B)
    val PesoWiseGold = Color(0xFFD4AF37)
    val Navy = Color(0xFF142B3A)
    val NavyDark = Color(0xFF0C1E29)
    val Emerald = Color(0xFF16865B)
    val EmeraldLight = Color(0xFF35B783)
    val Income = Color(0xFF2E9E6B)
    val Expense = Color(0xFFD64545)
    val Savings = Color(0xFF2F6FB0)
    val Warning = Color(0xFFE08A2E)
    val Background = Color(0xFFF5F7F8)
    val Surface = Color(0xFFFFFFFF)
    val DarkBackground = Color(0xFF0F1B24)
    val DarkSurface = Color(0xFF172833)
    val MutedText = Color(0xFF6B7C88)
}

private val LightColors = lightColorScheme(
    primary = AppColors.Navy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE9EF),
    onPrimaryContainer = AppColors.Navy,
    secondary = AppColors.Emerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6F1E5),
    onSecondaryContainer = Color(0xFF0B5138),
    tertiary = AppColors.Savings,
    background = AppColors.Background,
    onBackground = AppColors.Navy,
    surface = AppColors.Surface,
    onSurface = AppColors.Navy,
    surfaceVariant = Color(0xFFEAF0F3),
    onSurfaceVariant = AppColors.MutedText,
    error = AppColors.Expense,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9FC6DA),
    onPrimary = AppColors.NavyDark,
    primaryContainer = Color(0xFF1D3B4B),
    onPrimaryContainer = Color(0xFFD6E8F1),
    secondary = AppColors.EmeraldLight,
    onSecondary = Color(0xFF05271A),
    secondaryContainer = Color(0xFF124534),
    onSecondaryContainer = Color(0xFFC6F0DE),
    tertiary = Color(0xFF8FB8E8),
    background = AppColors.DarkBackground,
    onBackground = Color(0xFFE6EEF2),
    surface = AppColors.DarkSurface,
    onSurface = Color(0xFFE6EEF2),
    surfaceVariant = Color(0xFF223541),
    onSurfaceVariant = Color(0xFFA7BAC5),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF3B0000)
)

private val AppTypography = Typography()

@Composable
fun MyBudgetTheme(themeMode: String = "SYSTEM", content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        "DARK" -> true
        "LIGHT" -> false
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
