package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WindowWidthTier {
    NARROW,   // < 360dp (320dp compact phones)
    MOBILE,   // 360dp..599dp (standard phones)
    TABLET,   // 600dp..1023dp (foldables, tablets)
    DESKTOP   // >= 1024dp (large tablets, laptops, desktops)
}

@Immutable
data class CoinwiseResponsiveMetrics(
    val windowWidth: Dp,
    val windowHeight: Dp,
    val widthTier: WindowWidthTier,
    val isNarrowMobile: Boolean,
    val isCompactHeight: Boolean,
    val isWideLayout: Boolean,
    val isDesktop: Boolean,
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val cardPadding: Dp,
    val sectionSpacing: Dp,
    val itemSpacing: Dp,
    val singleColumnMaxWidth: Dp,
    val multiColumnMaxWidth: Dp,
    val typeScale: Float
) {
    val gridColumns: Int
        get() = when (widthTier) {
            WindowWidthTier.NARROW -> 1
            WindowWidthTier.MOBILE -> 1
            WindowWidthTier.TABLET -> 2
            WindowWidthTier.DESKTOP -> 2
        }

    val kpiColumns: Int
        get() = when {
            windowWidth < 340.dp -> 1
            windowWidth < 760.dp -> 2
            else -> 3
        }

    companion object {
        val Default = fromSize(400.dp, 800.dp)

        fun fromSize(width: Dp, height: Dp): CoinwiseResponsiveMetrics {
            val tier = when {
                width < 360.dp -> WindowWidthTier.NARROW
                width < 600.dp -> WindowWidthTier.MOBILE
                width < 1024.dp -> WindowWidthTier.TABLET
                else -> WindowWidthTier.DESKTOP
            }

            // Fluid clamp-style typography scaling between 0.90f (320dp) and 1.08f (1280dp+)
            val w = width.value
            val typeScale = when {
                w <= 320f -> 0.90f
                w < 380f -> 0.90f + ((w - 320f) / 60f) * 0.10f
                w <= 840f -> 1.00f
                w < 1280f -> 1.00f + ((w - 840f) / 440f) * 0.08f
                else -> 1.08f
            }.coerceIn(0.90f, 1.08f)

            val hPad = when (tier) {
                WindowWidthTier.NARROW -> 12.dp
                WindowWidthTier.MOBILE -> 16.dp
                WindowWidthTier.TABLET -> 24.dp
                WindowWidthTier.DESKTOP -> 32.dp
            }
            val cPad = when (tier) {
                WindowWidthTier.NARROW -> 14.dp
                WindowWidthTier.MOBILE -> 18.dp
                WindowWidthTier.TABLET -> 20.dp
                WindowWidthTier.DESKTOP -> 22.dp
            }
            val secSpacing = when (tier) {
                WindowWidthTier.NARROW -> 12.dp
                WindowWidthTier.MOBILE -> 16.dp
                WindowWidthTier.TABLET -> 18.dp
                WindowWidthTier.DESKTOP -> 20.dp
            }
            val itemSpace = when (tier) {
                WindowWidthTier.NARROW -> 8.dp
                WindowWidthTier.MOBILE -> 10.dp
                WindowWidthTier.TABLET -> 12.dp
                WindowWidthTier.DESKTOP -> 14.dp
            }

            return CoinwiseResponsiveMetrics(
                windowWidth = width,
                windowHeight = height,
                widthTier = tier,
                isNarrowMobile = tier == WindowWidthTier.NARROW,
                isCompactHeight = height < 600.dp,
                isWideLayout = width >= 760.dp,
                isDesktop = tier == WindowWidthTier.DESKTOP,
                horizontalPadding = hPad,
                verticalPadding = if (height < 600.dp) 8.dp else 12.dp,
                cardPadding = cPad,
                sectionSpacing = secSpacing,
                itemSpacing = itemSpace,
                singleColumnMaxWidth = 760.dp,
                multiColumnMaxWidth = 1180.dp,
                typeScale = typeScale
            )
        }
    }
}

val LocalCoinwiseMetrics = staticCompositionLocalOf { CoinwiseResponsiveMetrics.Default }

@Composable
fun rememberCoinwiseMetrics(): CoinwiseResponsiveMetrics = LocalCoinwiseMetrics.current
