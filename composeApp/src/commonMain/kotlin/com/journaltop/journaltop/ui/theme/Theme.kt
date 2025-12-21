package com.journaltop.journaltop.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

data class StatusColorScheme(
    val success: Color,
    val info: Color,
    val warning: Color,
    val danger: Color
)

val LocalStatusColorScheme = staticCompositionLocalOf {
    StatusColorScheme(
        success = Color(0xFF28A745),
        info = Color(0xFF17A2B8),
        warning = Color(0xFFFFC107),
        danger = Color(0xFFDC3545)
    )
}

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val bgColor = Color(0xFF20C997)
    val onBgColor = Color.Black
    val primaryColor = Color(0xFF17A2B8)

    val colorScheme = if (!darkTheme) {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = Color.White,
            background = bgColor,
            onBackground = onBgColor,
            surface = bgColor,
            onSurface = onBgColor,
            surfaceVariant = bgColor.copy(alpha = 0.9f),
            onSurfaceVariant = onBgColor.copy(alpha = 0.9f),
            error = Color(0xFFDC3545),
            onError = Color.White,
            errorContainer = Color(0xFFDC3545).copy(alpha = 0.1f),
            onErrorContainer = Color(0xFFDC3545)
        )
    } else {
        darkColorScheme(
            primary = primaryColor,
            onPrimary = Color.Black,
            background = bgColor,
            onBackground = Color.White,
            surface = bgColor,
            onSurface = Color.White,
            surfaceVariant = bgColor.copy(alpha = 0.9f),
            onSurfaceVariant = Color.White.copy(alpha = 0.9f),
            error = Color(0xFFDC3545),
            onError = Color.Black,
            errorContainer = Color(0xFFDC3545).copy(alpha = 0.3f),
            onErrorContainer = Color.White
        )
    }

    val statusColors = StatusColorScheme(
        success = Color(0xFF28A745),
        info = Color(0xFF17A2B8),
        warning = Color(0xFFFFC107),
        danger = Color(0xFFDC3545)
    )

    CompositionLocalProvider(LocalStatusColorScheme provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography(),
            content = content
        )
    }
}

object AppTheme {
    val status: StatusColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalStatusColorScheme.current
}