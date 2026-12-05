package com.example.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    onClick: (() -> Unit)? = null,
    highlightNeon: Boolean = false,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = LocalCoinwiseColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(stiffness = 600f),
        label = "cardPress"
    )

    val neonPulse = if (ext.isNeonEnabled) {
        val transition = rememberInfiniteTransition(label = "neonPulse")
        val alpha by transition.animateFloat(
            initialValue = 0.38f,
            targetValue = 0.78f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "neonAlpha"
        )
        alpha
    } else 0f

    val borderColor = when {
        ext.isNeonEnabled -> ext.neonHighlight.copy(alpha = if (highlightNeon) neonPulse else neonPulse * 0.65f)
        else -> ext.glassBorder
    }

    val shadowElevation = if (ext.isNeonEnabled) 10.dp else 4.dp
    val shadowColor = if (ext.isNeonEnabled) ext.neonHighlight.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.08f)

    val gradientBrush = Brush.linearGradient(
        colors = listOf(
            ext.glassSurface,
            if (ext.isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
            else MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
        ),
        start = Offset.Zero,
        end = Offset(600f, 600f)
    )

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(),
                        onClick = onClick
                    )
                } else Modifier
            ),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(if (ext.isNeonEnabled) 1.3.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .background(gradientBrush)
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun GlassHeroCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val ext = LocalCoinwiseColors.current
    val glowAlpha = if (ext.isNeonEnabled) 0.5f else 0.18f
    val borderBrush = if (ext.isNeonEnabled) {
        Brush.linearGradient(
            listOf(ext.neonHighlight, Color.White.copy(alpha = 0.45f), ext.neonHighlight)
        )
    } else {
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.10f))
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (ext.isNeonEnabled) 18.dp else 12.dp,
                shape = shape,
                ambientColor = ext.heroStart.copy(alpha = glowAlpha),
                spotColor = if (ext.isNeonEnabled) ext.neonHighlight else ext.heroEnd
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(ext.heroStart, ext.heroEnd),
                    start = Offset(0f, 0f),
                    end = Offset(900f, 700f)
                )
            )
            .drawBehind {
                // Subtle translucent ambient glass orb reflections
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = size.maxDimension * 0.42f,
                    center = Offset(size.width * 0.88f, size.height * 0.14f)
                )
                drawCircle(
                    color = if (ext.isNeonEnabled) ext.neonHighlight.copy(alpha = 0.15f)
                    else Color.White.copy(alpha = 0.05f),
                    radius = size.maxDimension * 0.32f,
                    center = Offset(size.width * 0.12f, size.height * 0.92f)
                )
                if (ext.isNeonEnabled) {
                    drawRoundRect(
                        color = ext.neonHighlight.copy(alpha = 0.18f),
                        cornerRadius = CornerRadius(26.dp.toPx(), 26.dp.toPx())
                    )
                }
            }
            .border(1.2.dp, borderBrush, shape)
            .padding(20.dp),
        content = content
    )
}
