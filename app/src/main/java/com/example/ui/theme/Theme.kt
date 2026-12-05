package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.model.AccentPreset

fun AccentPreset.toColor(darkTheme: Boolean): Color = when (this) {
    AccentPreset.HYPER_BLUE -> if (darkTheme) HyperBlueLight else HyperBlue
    AccentPreset.EMERALD -> if (darkTheme) EmeraldPulseLight else EmeraldPulse
    AccentPreset.VIOLET -> if (darkTheme) VioletGlowLight else VioletGlow
    AccentPreset.AMBER -> if (darkTheme) AmberGoldLight else AmberGold
    AccentPreset.CRIMSON -> if (darkTheme) CrimsonCoreLight else CrimsonCore
    AccentPreset.CYAN -> if (darkTheme) CyberCyanLight else CyberCyan
}

@Composable
fun HyperDeskTheme(
    darkTheme: Boolean = true,
    accentPreset: AccentPreset = AccentPreset.HYPER_BLUE,
    content: @Composable () -> Unit
) {
    val primaryColor = accentPreset.toColor(darkTheme)
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryColor,
            onPrimary = Color(0xFF06101F),
            primaryContainer = primaryColor.copy(alpha = 0.22f),
            onPrimaryContainer = primaryColor,
            secondary = CyberCyanLight,
            onSecondary = Color(0xFF051821),
            background = DarkDesktopBg,
            onBackground = DarkTextPrimary,
            surface = DarkWindowSurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkWindowContainer,
            onSurfaceVariant = DarkTextSecondary,
            outline = DarkWindowBorder,
            error = WindowCloseRed,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = Color.White,
            primaryContainer = primaryColor.copy(alpha = 0.16f),
            onPrimaryContainer = primaryColor,
            secondary = CyberCyan,
            onSecondary = Color.White,
            background = LightDesktopBg,
            onBackground = LightTextPrimary,
            surface = LightWindowSurface,
            onSurface = LightTextPrimary,
            surfaceVariant = LightWindowContainer,
            onSurfaceVariant = LightTextSecondary,
            outline = LightWindowBorder,
            error = WindowCloseRed,
            onError = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = HyperDeskTypography,
        content = content
    )
}
