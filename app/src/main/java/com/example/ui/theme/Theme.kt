package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

enum class AccentOption(
    val id: String,
    val labelFa: String,
    val primary: Color,
    val secondary: Color,
    val soft: Color,
) {
    INDIGO("indigo", "نیلی مدرن", IndigoPrimary, IndigoSecondary, IndigoSoft),
    EMERALD("emerald", "زمردی", EmeraldPrimary, EmeraldSecondary, EmeraldSoft),
    AMBER("amber", "طلایی لوکس", AmberPrimary, AmberSecondary, AmberSoft),
    ROSE("rose", "یاقوتی", RosePrimary, RoseSecondary, RoseSoft);

    companion object {
        fun fromId(id: String): AccentOption = entries.firstOrNull { it.id == id } ?: INDIGO
    }
}

enum class FontSizeOption(val id: String, val labelFa: String, val scale: Float) {
    SMALL("sm", "کوچک (فشرده)", 0.92f),
    MEDIUM("md", "استاندارد", 1.0f),
    LARGE("lg", "بزرگ (خوانایی بالا)", 1.12f);

    companion object {
        fun fromId(id: String): FontSizeOption = entries.firstOrNull { it.id == id } ?: MEDIUM
    }
}

@Immutable
data class HamrahExtras(
    val accent: AccentOption = AccentOption.INDIGO,
    val isDark: Boolean = true,
    val isAmoled: Boolean = false,
    val cardBorder: Color = Slate800,
    val cardBg: Color = Slate900,
    val elevatedBg: Color = Slate850,
    val subtleText: Color = Slate400,
)

val LocalHamrahExtras = staticCompositionLocalOf { HamrahExtras() }

private val HamrahShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun HamrahTheme(
    darkTheme: Boolean = true,
    amoled: Boolean = false,
    accent: AccentOption = AccentOption.INDIGO,
    fontScale: FontSizeOption = FontSizeOption.MEDIUM,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) {
        val bg = if (amoled) AmoledBlack else Slate950
        val surf = if (amoled) AmoledCard else Slate900
        val surfVar = if (amoled) Color(0xFF141820) else Slate800
        darkColorScheme(
            primary = accent.primary,
            onPrimary = Color.White,
            primaryContainer = accent.soft,
            onPrimaryContainer = Color.White,
            secondary = accent.secondary,
            onSecondary = Color.White,
            tertiary = GainGreen,
            onTertiary = Color.White,
            background = bg,
            onBackground = Slate100,
            surface = surf,
            onSurface = Slate100,
            surfaceVariant = surfVar,
            onSurfaceVariant = Slate400,
            outline = if (amoled) AmoledBorder else Slate700,
            outlineVariant = if (amoled) Color(0xFF1C2029) else Color(0xFF1B2538),
            error = LossRose,
            onError = Color.White,
        )
    } else {
        lightColorScheme(
            primary = accent.primary,
            onPrimary = Color.White,
            primaryContainer = accent.soft,
            onPrimaryContainer = accent.primary,
            secondary = accent.secondary,
            onSecondary = Color.White,
            tertiary = GainGreen,
            onTertiary = Color.White,
            background = Slate50,
            onBackground = Slate900,
            surface = Color.White,
            onSurface = Slate900,
            surfaceVariant = Slate100,
            onSurfaceVariant = Color(0xFF64748B),
            outline = Slate200,
            outlineVariant = Color(0xFFE9EEF5),
            error = LossRose,
            onError = Color.White,
        )
    }

    val extras = HamrahExtras(
        accent = accent,
        isDark = darkTheme,
        isAmoled = darkTheme && amoled,
        cardBorder = when {
            darkTheme && amoled -> AmoledBorder
            darkTheme -> Slate800
            else -> Slate200
        },
        cardBg = when {
            darkTheme && amoled -> AmoledCard
            darkTheme -> Slate900
            else -> Color.White
        },
        elevatedBg = when {
            darkTheme && amoled -> Color(0xFF151922)
            darkTheme -> Slate850
            else -> Slate100
        },
        subtleText = if (darkTheme) Slate400 else Color(0xFF64748B),
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalHamrahExtras provides extras,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildHamrahTypography(fontScale.scale),
            shapes = HamrahShapes,
            content = content,
        )
    }
}
