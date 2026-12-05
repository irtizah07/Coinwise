package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class CoinwiseExtendedColors(
    val themeMode: CoinwiseThemeMode,
    val isDark: Boolean,
    val isNeonEnabled: Boolean,
    val income: Color,
    val expense: Color,
    val warning: Color,
    val textSecondary: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val neonHighlight: Color,
    val subtleSurface: Color
)

val LocalCoinwiseColors = staticCompositionLocalOf {
    CoinwiseExtendedColors(
        themeMode = CoinwiseThemeMode.COINWISE_BLUE,
        isDark = false,
        isNeonEnabled = false,
        income = IncomeEmerald,
        expense = ExpenseCoral,
        warning = WarningAmber,
        textSecondary = BlueTextSecondary,
        glassSurface = Color.White.copy(alpha = 0.78f),
        glassBorder = BlueSecondary,
        heroStart = BluePrimary,
        heroEnd = BluePrimaryDark,
        neonHighlight = NeonCyanHighlight,
        subtleSurface = BlueSecondary.copy(alpha = 0.45f)
    )
}

private val CoinwiseShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun CoinwiseTheme(
    themeMode: CoinwiseThemeMode = CoinwiseThemeMode.COINWISE_BLUE,
    neonEnabled: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = themeMode == CoinwiseThemeMode.DARK

    val targetPrimary = when (themeMode) {
        CoinwiseThemeMode.WHITE -> WhitePrimary
        CoinwiseThemeMode.DARK -> DarkPrimary
        CoinwiseThemeMode.GREEN -> GreenPrimary
        CoinwiseThemeMode.COINWISE_BLUE -> BluePrimary
    }
    val targetSecondary = when (themeMode) {
        CoinwiseThemeMode.WHITE -> WhiteSecondary
        CoinwiseThemeMode.DARK -> DarkSecondary
        CoinwiseThemeMode.GREEN -> GreenSecondary
        CoinwiseThemeMode.COINWISE_BLUE -> BlueSecondary
    }
    val targetBackground = when (themeMode) {
        CoinwiseThemeMode.WHITE -> WhiteBackground
        CoinwiseThemeMode.DARK -> DarkBackground
        CoinwiseThemeMode.GREEN -> GreenBackground
        CoinwiseThemeMode.COINWISE_BLUE -> BlueBackground
    }
    val targetSurface = when (themeMode) {
        CoinwiseThemeMode.WHITE -> WhiteSurface
        CoinwiseThemeMode.DARK -> DarkSurface
        CoinwiseThemeMode.GREEN -> GreenSurface
        CoinwiseThemeMode.COINWISE_BLUE -> BlueSurface
    }
    val targetOnBackground = when (themeMode) {
        CoinwiseThemeMode.WHITE -> WhiteTextPrimary
        CoinwiseThemeMode.DARK -> DarkTextPrimary
        CoinwiseThemeMode.GREEN -> GreenTextPrimary
        CoinwiseThemeMode.COINWISE_BLUE -> BlueTextPrimary
    }
    val targetTextSecondary = when (themeMode) {
        CoinwiseThemeMode.WHITE -> WhiteTextSecondary
        CoinwiseThemeMode.DARK -> DarkTextSecondary
        CoinwiseThemeMode.GREEN -> GreenTextSecondary
        CoinwiseThemeMode.COINWISE_BLUE -> BlueTextSecondary
    }
    val targetHeroStart = when (themeMode) {
        CoinwiseThemeMode.WHITE -> Color(0xFF2563EB)
        CoinwiseThemeMode.DARK -> Color(0xFF1E3A8A)
        CoinwiseThemeMode.GREEN -> Color(0xFF15803D)
        CoinwiseThemeMode.COINWISE_BLUE -> BluePrimary
    }
    val targetHeroEnd = when (themeMode) {
        CoinwiseThemeMode.WHITE -> Color(0xFF1E40AF)
        CoinwiseThemeMode.DARK -> Color(0xFF0F172A)
        CoinwiseThemeMode.GREEN -> Color(0xFF166534)
        CoinwiseThemeMode.COINWISE_BLUE -> BluePrimaryDark
    }

    val animSpec = tween<Color>(durationMillis = 280)
    val primary by animateColorAsState(targetPrimary, animSpec, label = "primary")
    val secondary by animateColorAsState(targetSecondary, animSpec, label = "secondary")
    val background by animateColorAsState(targetBackground, animSpec, label = "background")
    val surface by animateColorAsState(targetSurface, animSpec, label = "surface")
    val onBackground by animateColorAsState(targetOnBackground, animSpec, label = "onBg")
    val textSecondary by animateColorAsState(targetTextSecondary, animSpec, label = "textSec")
    val heroStart by animateColorAsState(targetHeroStart, animSpec, label = "heroStart")
    val heroEnd by animateColorAsState(targetHeroEnd, animSpec, label = "heroEnd")

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = DarkSecondary,
            onPrimaryContainer = DarkTextPrimary,
            secondary = secondary,
            onSecondary = DarkTextPrimary,
            secondaryContainer = Color(0xFF1E293B),
            onSecondaryContainer = DarkTextPrimary,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onBackground,
            surfaceVariant = Color(0xFF1E293B),
            onSurfaceVariant = textSecondary,
            outline = if (neonEnabled) NeonBlueGlow.copy(alpha = 0.55f) else Color(0xFF334155),
            error = ExpenseCoral,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = secondary,
            onPrimaryContainer = onBackground,
            secondary = secondary,
            onSecondary = onBackground,
            secondaryContainer = secondary.copy(alpha = 0.65f),
            onSecondaryContainer = onBackground,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onBackground,
            surfaceVariant = if (themeMode == CoinwiseThemeMode.GREEN) Color(0xFFE8F9EE) else Color(0xFFF1F5F9),
            onSurfaceVariant = textSecondary,
            outline = if (neonEnabled) NeonBlueGlow.copy(alpha = 0.6f) else Color(0xFFE2E8F0),
            error = ExpenseCoral,
            onError = Color.White
        )
    }

    val extended = CoinwiseExtendedColors(
        themeMode = themeMode,
        isDark = isDark,
        isNeonEnabled = neonEnabled,
        income = IncomeEmerald,
        expense = ExpenseCoral,
        warning = WarningAmber,
        textSecondary = textSecondary,
        glassSurface = if (isDark) surface.copy(alpha = 0.82f) else surface.copy(alpha = 0.86f),
        glassBorder = when {
            neonEnabled -> NeonCyanHighlight.copy(alpha = 0.65f)
            isDark -> Color.White.copy(alpha = 0.10f)
            else -> secondary.copy(alpha = 0.9f)
        },
        heroStart = heroStart,
        heroEnd = heroEnd,
        neonHighlight = if (themeMode == CoinwiseThemeMode.GREEN && !neonEnabled) Color(0xFF22C55E) else NeonCyanHighlight,
        subtleSurface = if (isDark) Color(0xFF1E293B).copy(alpha = 0.7f) else secondary.copy(alpha = 0.45f)
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    BoxWithConstraints(propagateMinConstraints = true) {
        val resolvedWidth = if (constraints.hasBoundedWidth) maxWidth else 400.dp
        val resolvedHeight = if (constraints.hasBoundedHeight) maxHeight else 800.dp
        val metrics = remember(resolvedWidth, resolvedHeight) {
            CoinwiseResponsiveMetrics.fromSize(resolvedWidth, resolvedHeight)
        }
        val typography = remember(metrics.typeScale) {
            scaledCoinwiseTypography(metrics.typeScale)
        }

        CompositionLocalProvider(
            LocalCoinwiseColors provides extended,
            LocalCoinwiseMetrics provides metrics
        ) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = typography,
                shapes = CoinwiseShapes,
                content = content
            )
        }
    }
}
