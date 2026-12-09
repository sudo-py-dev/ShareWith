package com.share.with.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.share.with.state.AppState

private val DarkColorScheme =
    darkColorScheme(
        primary = Color(0xFF8AB4F8),
        onPrimary = Color(0xFF062E6F),
        primaryContainer = Color(0xFF174EA6),
        onPrimaryContainer = Color(0xFFD2E3FC),
        secondary = Color(0xFFBDC1C6),
        onSecondary = Color(0xFF202124),
        secondaryContainer = Color(0xFF3B4A63),
        onSecondaryContainer = Color(0xFFD2E3FC),
        tertiary = Color(0xFFFDD663),
        onTertiary = Color(0xFF3F2E00),
        background = Color(0xFF202124),
        onBackground = Color(0xFFE8EAED),
        surface = Color(0xFF292A2D),
        onSurface = Color(0xFFE8EAED),
        surfaceVariant = Color(0xFF3C4043),
        onSurfaceVariant = Color(0xFFBDC1C6),
        outline = Color(0xFF5F6368),
        outlineVariant = Color(0xFF3C4043),
        surfaceContainerLowest = Color(0xFF202124),
        surfaceContainerLow = Color(0xFF292A2D),
        surfaceContainer = Color(0xFF303134),
        surfaceContainerHigh = Color(0xFF3C4043),
        surfaceContainerHighest = Color(0xFF45474A),
        error = Color(0xFFF28B82),
        onError = Color(0xFF601410),
        errorContainer = Color(0xFF8C1D18),
        onErrorContainer = Color(0xFFFAD2CF),
    )

private val LightColorScheme =
    lightColorScheme(
        primary = Color(0xFF1A73E8),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD2E3FC),
        onPrimaryContainer = Color(0xFF174EA6),
        secondary = Color(0xFF5F6368),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE8F0FE),
        onSecondaryContainer = Color(0xFF174EA6),
        tertiary = Color(0xFFF9AB00),
        onTertiary = Color(0xFF3F2E00),
        background = Color(0xFFF8F9FA),
        onBackground = Color(0xFF202124),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF202124),
        surfaceVariant = Color(0xFFF1F3F4),
        onSurfaceVariant = Color(0xFF5F6368),
        outline = Color(0xFFDADCE0),
        outlineVariant = Color(0xFFE8EAED),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF8F9FA),
        surfaceContainer = Color(0xFFF1F3F4),
        surfaceContainerHigh = Color(0xFFE8EAED),
        surfaceContainerHighest = Color(0xFFDADCE0),
        error = Color(0xFFD93025),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFAD2CF),
        onErrorContainer = Color(0xFF8C1D18),
    )

private val AppTypography =
    Typography(
        headlineLarge =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 40.sp,
                letterSpacing = (-0.5).sp,
            ),
        titleLarge =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                letterSpacing = 0.sp,
            ),
        bodyLarge =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.5.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.5.sp,
            ),
    )

private val AppMaterialShapes =
    Shapes(
        extraSmall = AppShapes.small,
        small = AppShapes.small,
        medium = AppShapes.medium,
        large = AppShapes.large,
        extraLarge = AppShapes.large,
    )

@Composable
fun ShareWithTheme(
    themeMode: String = AppState.selectedTheme,
    content: @Composable () -> Unit,
) {
    val darkTheme =
        when (themeMode) {
            "Dark" -> true
            "Light" -> false
            else -> isSystemInDarkTheme()
        }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppMaterialShapes,
        content = content,
    )
}
