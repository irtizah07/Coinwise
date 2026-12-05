package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BluePrimaryDark
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.MonoFontFamily
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }
}

@Composable
fun rememberDeviceTiltOffset(enabled: Boolean): State<Offset> {
    val context = LocalContext.current
    val tiltState = remember { mutableStateOf(Offset.Zero) }

    DisposableEffect(enabled) {
        if (!enabled) {
            tiltState.value = Offset.Zero
            return@DisposableEffect onDispose {}
        }
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sensorManager == null || sensor == null) {
            return@DisposableEffect onDispose {}
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = (-event.values[0] / 9.8f).coerceIn(-1f, 1f)
                val y = ((event.values[1] - 4.5f) / 9.8f).coerceIn(-1f, 1f)
                tiltState.value = Offset(x * 10f, y * 8f)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    return tiltState
}

/**
 * Quiet, battery-friendly animated background featuring floating geometric shapes,
 * soft radial blue gradients, slow particles, and blurred translucent circles.
 */
@Composable
fun WelcomeAmbientBackground(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val ext = LocalCoinwiseColors.current
    val bgColor = MaterialTheme.colorScheme.background
    val primary = MaterialTheme.colorScheme.primary

    val drift = if (reducedMotion) 0f else {
        val transition = rememberInfiniteTransition(label = "bgDrift")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bgAngle"
        )
        value
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft blue radial glow top-right
            val topRightCenter = Offset(w * 0.86f + cos(drift) * 16f, h * 0.12f + sin(drift) * 14f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primary.copy(alpha = if (ext.isDark) 0.20f else 0.13f),
                        Color.Transparent
                    ),
                    center = topRightCenter,
                    radius = size.maxDimension * 0.50f
                ),
                radius = size.maxDimension * 0.50f,
                center = topRightCenter
            )

            // Soft emerald/blue radial glow bottom-left
            val bottomLeftCenter = Offset(w * 0.14f - sin(drift) * 16f, h * 0.78f + cos(drift) * 12f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        IncomeEmerald.copy(alpha = if (ext.isDark) 0.12f else 0.08f),
                        Color.Transparent
                    ),
                    center = bottomLeftCenter,
                    radius = size.maxDimension * 0.45f
                ),
                radius = size.maxDimension * 0.45f,
                center = bottomLeftCenter
            )

            // Quiet floating geometric accents
            val shapeTint = primary.copy(alpha = if (ext.isDark) 0.09f else 0.06f)
            val ringTint = BlueSecondary.copy(alpha = if (ext.isDark) 0.10f else 0.45f)

            rotate(
                degrees = 16f + sin(drift) * 7f,
                pivot = Offset(w * 0.12f, h * 0.20f)
            ) {
                drawRoundRect(
                    color = shapeTint,
                    topLeft = Offset(w * 0.07f, h * 0.17f + cos(drift) * 10f),
                    size = Size(48.dp.toPx(), 48.dp.toPx()),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                )
            }

            drawCircle(
                color = ringTint,
                radius = 20.dp.toPx(),
                center = Offset(w * 0.90f, h * 0.42f + sin(drift) * 12f),
                style = Stroke(width = 1.8.dp.toPx())
            )

            rotate(
                degrees = -20f + cos(drift) * 8f,
                pivot = Offset(w * 0.85f, h * 0.78f)
            ) {
                drawRoundRect(
                    color = IncomeEmerald.copy(alpha = 0.07f),
                    topLeft = Offset(w * 0.80f, h * 0.75f + sin(drift) * 8f),
                    size = Size(40.dp.toPx(), 40.dp.toPx()),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                )
            }

            // Slow subtle ambient particles
            val particles = listOf(
                Offset(w * 0.24f, h * 0.14f),
                Offset(w * 0.72f, h * 0.26f),
                Offset(w * 0.18f, h * 0.56f),
                Offset(w * 0.84f, h * 0.62f),
                Offset(w * 0.48f, h * 0.86f)
            )
            particles.forEachIndexed { i, p ->
                val px = p.x + cos(drift + i * 1.1f) * 12.dp.toPx()
                val py = p.y + sin(drift * 0.8f + i * 1.3f) * 10.dp.toPx()
                drawCircle(
                    color = (if (i % 2 == 0) primary else IncomeEmerald).copy(alpha = 0.18f),
                    radius = (2.5.dp.toPx() + (i % 2) * 1.dp.toPx()),
                    center = Offset(px, py)
                )
            }
        }

        // Blurred translucent ambient orbs
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-32).dp, y = 64.dp)
                .size(110.dp)
                .blur(30.dp)
                .background(primary.copy(alpha = 0.08f), CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 28.dp, y = (-80).dp)
                .size(130.dp)
                .blur(36.dp)
                .background(IncomeEmerald.copy(alpha = 0.07f), CircleShape)
        )

        content()
    }
}

/**
 * 8-Stage Seamless Financial Growth Storytelling Hero Illustration.
 * Includes:
 * 1. Coin appears -> 2. Additional coins float in -> 3. Growing stack ->
 * 4. Small plant grows -> 5. Plant becomes stylized tree ->
 * 6. Upward financial graph appears -> 7. Savings progress & rupee indicators ->
 * 8. Complete growth composition with subtle parallax, touch drag & desktop hover reaction.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun WelcomeHeroIllustration(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    val tiltOffset by rememberDeviceTiltOffset(enabled = !reducedMotion)
    var pointerOffset by remember { mutableStateOf(Offset.Zero) }
    val hoverSource = remember { MutableInteractionSource() }
    val isHovered by hoverSource.collectIsHoveredAsState()

    val smoothX by animateFloatAsState(
        targetValue = pointerOffset.x,
        animationSpec = spring(stiffness = 240f),
        label = "ptrX"
    )
    val smoothY by animateFloatAsState(
        targetValue = pointerOffset.y,
        animationSpec = spring(stiffness = 240f),
        label = "ptrY"
    )
    val hoverScale by animateFloatAsState(
        targetValue = if (isHovered && !reducedMotion) 1.02f else 1f,
        animationSpec = spring(stiffness = 320f),
        label = "heroHoverScale"
    )
    val activeShift = Offset(tiltOffset.x + smoothX, tiltOffset.y + smoothY)

    val storyPhase = if (reducedMotion) 0.92f else {
        val transition = rememberInfiniteTransition(label = "heroStory")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "storyPhase"
        )
        p
    }

    val floatCycle = if (reducedMotion) 0f else {
        val transition = rememberInfiniteTransition(label = "heroFloat")
        val f by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "floatAngle"
        )
        f
    }

    Box(
        modifier = modifier
            .semantics {
                contentDescription = "Animated financial growth illustration showing stacked coins, a growing tree, an upward chart, and savings progress"
            }
            .hoverable(hoverSource)
            .graphicsLayer {
                scaleX = hoverScale
                scaleY = hoverScale
            }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.type == PointerEventType.Move) {
                            val pos = event.changes.firstOrNull()?.position ?: continue
                            val nx = ((pos.x / size.width.coerceAtLeast(1)) - 0.5f) * 28f
                            val ny = ((pos.y / size.height.coerceAtLeast(1)) - 0.5f) * 22f
                            pointerOffset = Offset(nx.coerceIn(-20f, 20f), ny.coerceIn(-16f, 16f))
                        } else if (event.type == PointerEventType.Exit) {
                            pointerOffset = Offset.Zero
                        }
                    }
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = { pointerOffset = Offset.Zero },
                    onDragCancel = { pointerOffset = Offset.Zero }
                ) { change, dragAmount ->
                    change.consume()
                    pointerOffset = Offset(
                        (pointerOffset.x + dragAmount.x * 0.25f).coerceIn(-22f, 22f),
                        (pointerOffset.y + dragAmount.y * 0.25f).coerceIn(-16f, 16f)
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f + activeShift.x * 0.45f
            val baseY = h * 0.78f + activeShift.y * 0.30f

            val loopAlpha = if (storyPhase > 0.95f && !reducedMotion) {
                1f - ((storyPhase - 0.95f) / 0.05f)
            } else 1f

            // Ambient central glass halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BlueSecondary.copy(alpha = 0.65f * loopAlpha),
                        BluePrimary.copy(alpha = 0.12f * loopAlpha),
                        Color.Transparent
                    ),
                    center = Offset(cx, h * 0.50f),
                    radius = minOf(w, h) * 0.46f
                ),
                radius = minOf(w, h) * 0.46f,
                center = Offset(cx, h * 0.50f)
            )

            // Stage 6 (0.72..0.95): Upward-moving financial growth graph in the backdrop
            val graphProg = ((storyPhase - 0.72f) / 0.16f).coerceIn(0f, 1f)
            if (graphProg > 0f) {
                val gPoints = listOf(
                    Offset(w * 0.12f, h * 0.74f),
                    Offset(w * 0.30f, h * 0.64f),
                    Offset(w * 0.48f, h * 0.55f),
                    Offset(w * 0.67f, h * 0.38f),
                    Offset(w * 0.86f, h * 0.22f)
                )
                val fullPath = Path().apply {
                    moveTo(gPoints.first().x, gPoints.first().y)
                    for (i in 1 until gPoints.size) {
                        val p0 = gPoints[i - 1]
                        val p1 = gPoints[i]
                        val mx = (p0.x + p1.x) / 2f
                        cubicTo(mx, p0.y, mx, p1.y, p1.x, p1.y)
                    }
                }
                val clipWidth = w * (0.12f + 0.76f * graphProg)
                drawPath(
                    path = fullPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            BluePrimary.copy(alpha = 0.28f * loopAlpha * graphProg),
                            IncomeEmerald.copy(alpha = 0.52f * loopAlpha * graphProg)
                        ),
                        startX = w * 0.12f,
                        endX = clipWidth.coerceAtLeast(w * 0.14f)
                    ),
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                )

                if (graphProg > 0.70f) {
                    val endPt = gPoints.last()
                    val dotAlpha = ((graphProg - 0.70f) / 0.30f) * loopAlpha
                    drawCircle(
                        color = IncomeEmerald.copy(alpha = 0.22f * dotAlpha),
                        radius = 13.dp.toPx(),
                        center = endPt
                    )
                    drawCircle(
                        color = IncomeEmerald.copy(alpha = dotAlpha),
                        radius = 4.5.dp.toPx(),
                        center = endPt
                    )
                }
            }

            // Stage 1 (0.00..0.12): Base coin appears
            val c1Prog = (storyPhase / 0.12f).coerceIn(0f, 1f)
            val stackX = cx - 44.dp.toPx()
            if (c1Prog > 0f) {
                drawCoinDisc(
                    center = Offset(stackX, baseY),
                    radiusX = 24.dp.toPx() * (0.5f + 0.5f * c1Prog),
                    radiusY = 9.dp.toPx() * (0.5f + 0.5f * c1Prog),
                    alpha = c1Prog * loopAlpha,
                    rimColor = BluePrimaryDark,
                    topColor = Color(0xFFFBBF24)
                )
            }

            // Stage 2 (0.12..0.28): Coins float gently toward center
            val floatProg = ((storyPhase - 0.12f) / 0.16f).coerceIn(0f, 1f)
            if (storyPhase in 0.12f..0.34f) {
                val convergeAlpha = (if (floatProg < 0.8f) 1f else 1f - (floatProg - 0.8f) / 0.2f) * loopAlpha
                val origins = listOf(
                    Offset(w * 0.14f, h * 0.34f),
                    Offset(w * 0.84f, h * 0.36f),
                    Offset(w * 0.20f, h * 0.78f),
                    Offset(w * 0.78f, h * 0.74f)
                )
                origins.forEachIndexed { idx, start ->
                    val t = FastOutSlowInEasing.transform(floatProg)
                    val target = Offset(stackX, baseY - (idx + 1) * 9.dp.toPx())
                    val pos = Offset(
                        start.x + (target.x - start.x) * t + activeShift.x * 0.4f,
                        start.y + (target.y - start.y) * t + sin(t * PI).toFloat() * -18.dp.toPx()
                    )
                    drawSpinningCoin(
                        center = pos,
                        radius = 12.dp.toPx(),
                        spinAngle = t * 3f + idx,
                        alpha = convergeAlpha * 0.9f
                    )
                }
            }

            // Stage 3 (0.26..0.44): Growing stack of 5 coins
            val stackProg = ((storyPhase - 0.26f) / 0.18f).coerceIn(0f, 1f)
            if (stackProg > 0f) {
                for (level in 1..4) {
                    val itemProg = ((stackProg - (level - 1) * 0.22f) / 0.28f).coerceIn(0f, 1f)
                    if (itemProg > 0f) {
                        val dropOffset = (1f - FastOutSlowInEasing.transform(itemProg)) * 18.dp.toPx()
                        drawCoinDisc(
                            center = Offset(stackX, baseY - level * 8.dp.toPx() - dropOffset),
                            radiusX = 24.dp.toPx(),
                            radiusY = 9.dp.toPx(),
                            alpha = itemProg * loopAlpha,
                            rimColor = if (level % 2 == 0) BluePrimary else Color(0xFFD97706),
                            topColor = if (level % 2 == 0) Color(0xFF93C5FD) else Color(0xFFFCD34D)
                        )
                    }
                }
            }

            // Stage 4 & 5 (0.40..0.72): Small plant sprouts -> stylized financial tree
            val sproutProg = ((storyPhase - 0.40f) / 0.16f).coerceIn(0f, 1f)
            val treeProg = ((storyPhase - 0.54f) / 0.20f).coerceIn(0f, 1f)
            val treeBaseX = cx + 28.dp.toPx()

            if (sproutProg > 0f) {
                val stemHeight = (36.dp.toPx() * sproutProg) + (78.dp.toPx() * FastOutSlowInEasing.transform(treeProg))
                val trunkWidth = (3.5.dp.toPx() + 5.5.dp.toPx() * treeProg)
                val trunkPath = Path().apply {
                    moveTo(treeBaseX, baseY + 4.dp.toPx())
                    quadraticTo(
                        treeBaseX - 6.dp.toPx() * treeProg,
                        baseY - stemHeight * 0.5f,
                        treeBaseX + 2.dp.toPx(),
                        baseY - stemHeight
                    )
                }
                drawPath(
                    path = trunkPath,
                    color = Color(0xFF0F766E).copy(alpha = loopAlpha),
                    style = Stroke(width = trunkWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                val leafScale = sproutProg * (1f - treeProg * 0.6f)
                if (leafScale > 0.05f) {
                    val leafY = baseY - (36.dp.toPx() * sproutProg) * 0.82f
                    drawOval(
                        color = IncomeEmerald.copy(alpha = 0.9f * loopAlpha),
                        topLeft = Offset(treeBaseX - 18.dp.toPx() * leafScale, leafY - 8.dp.toPx()),
                        size = Size(16.dp.toPx() * leafScale, 10.dp.toPx() * leafScale)
                    )
                    drawOval(
                        color = Color(0xFF34D399).copy(alpha = 0.9f * loopAlpha),
                        topLeft = Offset(treeBaseX + 2.dp.toPx(), leafY - 12.dp.toPx()),
                        size = Size(16.dp.toPx() * leafScale, 10.dp.toPx() * leafScale)
                    )
                }

                if (treeProg > 0f) {
                    val t = FastOutSlowInEasing.transform(treeProg)
                    val crownCenter = Offset(treeBaseX + 2.dp.toPx(), baseY - stemHeight - 10.dp.toPx())

                    if (t > 0.25f) {
                        val bAlpha = ((t - 0.25f) / 0.75f) * loopAlpha
                        drawLine(
                            color = Color(0xFF0F766E).copy(alpha = bAlpha),
                            start = Offset(treeBaseX, baseY - stemHeight * 0.68f),
                            end = Offset(treeBaseX - 24.dp.toPx() * t, baseY - stemHeight * 0.90f),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color(0xFF0F766E).copy(alpha = bAlpha),
                            start = Offset(treeBaseX, baseY - stemHeight * 0.62f),
                            end = Offset(treeBaseX + 26.dp.toPx() * t, baseY - stemHeight * 0.86f),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF34D399).copy(alpha = loopAlpha), IncomeEmerald.copy(alpha = loopAlpha))
                        ),
                        radius = 30.dp.toPx() * t,
                        center = Offset(crownCenter.x - 22.dp.toPx() * t, crownCenter.y + 12.dp.toPx())
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF60A5FA).copy(alpha = 0.9f * loopAlpha), BluePrimary.copy(alpha = 0.85f * loopAlpha))
                        ),
                        radius = 28.dp.toPx() * t,
                        center = Offset(crownCenter.x + 24.dp.toPx() * t, crownCenter.y + 10.dp.toPx())
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF6EE7B7).copy(alpha = loopAlpha), Color(0xFF059669).copy(alpha = loopAlpha))
                        ),
                        radius = 36.dp.toPx() * t,
                        center = crownCenter
                    )
                }
            }

            // Stage 7 & 8 (0.68..0.95): Orbiting coins & soft glowing particles
            val particleProg = ((storyPhase - 0.68f) / 0.18f).coerceIn(0f, 1f)
            if (particleProg > 0f) {
                val pAlpha = particleProg * loopAlpha
                val orbitCoins = listOf(
                    Offset(treeBaseX - 46.dp.toPx(), baseY - 122.dp.toPx()),
                    Offset(treeBaseX + 48.dp.toPx(), baseY - 114.dp.toPx()),
                    Offset(treeBaseX + 6.dp.toPx(), baseY - 166.dp.toPx())
                )
                orbitCoins.forEachIndexed { idx, pt ->
                    drawSpinningCoin(
                        center = Offset(
                            pt.x + activeShift.x * (0.6f + idx * 0.15f),
                            pt.y + sin(floatCycle + idx * 1.4f) * 5.dp.toPx() + activeShift.y * 0.4f
                        ),
                        radius = 10.dp.toPx() * particleProg,
                        spinAngle = floatCycle + idx,
                        alpha = pAlpha
                    )
                }

                val sparks = listOf(
                    Offset(w * 0.22f, h * 0.30f),
                    Offset(w * 0.78f, h * 0.24f),
                    Offset(w * 0.32f, h * 0.48f),
                    Offset(w * 0.74f, h * 0.54f),
                    Offset(w * 0.56f, h * 0.16f)
                )
                sparks.forEachIndexed { idx, sp ->
                    val pulse = 0.5f + 0.5f * sin(floatCycle * 1.3f + idx)
                    drawCircle(
                        color = (if (idx % 2 == 0) BluePrimary else IncomeEmerald).copy(alpha = 0.45f * pAlpha * pulse),
                        radius = (3.dp.toPx() + 2.dp.toPx() * pulse),
                        center = Offset(sp.x + activeShift.x * 0.5f, sp.y + activeShift.y * 0.5f)
                    )
                }
            }

            // Ground pedestal shadow
            drawOval(
                color = BluePrimaryDark.copy(alpha = 0.08f * loopAlpha),
                topLeft = Offset(cx - 88.dp.toPx(), baseY + 4.dp.toPx()),
                size = Size(176.dp.toPx(), 16.dp.toPx())
            )
        }

        // Subtle floating Rupee badge & Savings indicator pills orbiting the tree
        val rupeeBob = sin(floatCycle) * 5f
        val growthBob = cos(floatCycle + 1.1f) * 5f

        Surface(
            shape = CircleShape,
            color = ext.glassSurface.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, ext.glassBorder),
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 18.dp, top = 16.dp)
                .offset {
                    IntOffset(
                        (activeShift.x * 0.6f).roundToInt(),
                        (rupeeBob + activeShift.y * 0.5f).roundToInt()
                    )
                }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CurrencyRupee,
                    contentDescription = null,
                    tint = BluePrimary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "75% Goal",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = BluePrimary
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = ext.glassSurface.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, IncomeEmerald.copy(alpha = 0.45f)),
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 16.dp, top = 26.dp)
                .offset {
                    IntOffset(
                        (activeShift.x * 0.7f).roundToInt(),
                        (growthBob + activeShift.y * 0.5f).roundToInt()
                    )
                }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = IncomeEmerald,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "+18.4%",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = IncomeEmerald
                )
            }
        }
    }
}

private fun DrawScope.drawCoinDisc(
    center: Offset,
    radiusX: Float,
    radiusY: Float,
    alpha: Float,
    rimColor: Color,
    topColor: Color
) {
    val thickness = 6.dp.toPx()
    drawOval(
        color = rimColor.copy(alpha = alpha),
        topLeft = Offset(center.x - radiusX, center.y - radiusY + thickness),
        size = Size(radiusX * 2f, radiusY * 2f)
    )
    drawRect(
        color = rimColor.copy(alpha = alpha),
        topLeft = Offset(center.x - radiusX, center.y),
        size = Size(radiusX * 2f, thickness)
    )
    drawOval(
        color = topColor.copy(alpha = alpha),
        topLeft = Offset(center.x - radiusX, center.y - radiusY),
        size = Size(radiusX * 2f, radiusY * 2f)
    )
    drawOval(
        color = Color.White.copy(alpha = 0.45f * alpha),
        topLeft = Offset(center.x - radiusX * 0.68f, center.y - radiusY * 0.65f),
        size = Size(radiusX * 1.36f, radiusY * 1.3f),
        style = Stroke(width = 1.2.dp.toPx())
    )
}

private fun DrawScope.drawSpinningCoin(
    center: Offset,
    radius: Float,
    spinAngle: Float,
    alpha: Float
) {
    if (radius <= 0.5f || alpha <= 0.02f) return
    val scaleX = abs(cos(spinAngle)).coerceIn(0.28f, 1f)
    val rx = radius * scaleX
    drawOval(
        color = Color(0xFFF59E0B).copy(alpha = alpha),
        topLeft = Offset(center.x - rx, center.y - radius),
        size = Size(rx * 2f, radius * 2f)
    )
    drawOval(
        color = Color(0xFFFDE68A).copy(alpha = alpha),
        topLeft = Offset(center.x - rx * 0.72f, center.y - radius * 0.72f),
        size = Size(rx * 1.44f, radius * 1.44f),
        style = Stroke(width = 1.4.dp.toPx())
    )
}

/**
 * Custom animated illustrations for each of the 3 Onboarding Slides:
 * 0: Know Your Money (animated transaction cards)
 * 1: Understand Your Habits (animated bar + donut chart)
 * 2: Build Your Future (growing savings tree & circular progress)
 */
@Composable
fun OnboardingSlideIllustration(
    slideIndex: Int,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    val animPhase = if (reducedMotion) 1f else {
        val transition = rememberInfiniteTransition(label = "slideAnim")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(4500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "slideWave"
        )
        p
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when (slideIndex) {
            0 -> {
                val bob1 = if (reducedMotion) 0f else sin(animPhase) * 6f
                val bob2 = if (reducedMotion) 0f else cos(animPhase) * 6f
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(0.90f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ext.glassSurface,
                        border = BorderStroke(1.dp, IncomeEmerald.copy(alpha = 0.4f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(0, bob1.roundToInt()) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Surface(shape = CircleShape, color = IncomeEmerald.copy(alpha = 0.15f), modifier = Modifier.size(38.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Income", tint = IncomeEmerald)
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("Monthly Salary (Demo)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Bank Transfer • Today", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                                }
                            }
                            Text("+₹25,000", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = IncomeEmerald)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ext.glassSurface,
                        border = BorderStroke(1.dp, ExpenseCoral.copy(alpha = 0.4f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(0, bob2.roundToInt()) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Surface(shape = CircleShape, color = ExpenseCoral.copy(alpha = 0.15f), modifier = Modifier.size(38.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Expense", tint = ExpenseCoral)
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("Groceries & Dining (Demo)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("UPI • Food", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                                }
                            }
                            Text("-₹680", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = ExpenseCoral)
                        }
                    }
                }
            }
            1 -> {
                val barHeights = listOf(0.45f, 0.74f, 0.56f, 0.92f, 0.66f)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ext.glassSurface,
                    border = BorderStroke(1.dp, ext.glassBorder),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth(0.90f)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .padding(20.dp)
                    ) {
                        val slot = size.width / barHeights.size
                        val barW = slot * 0.48f
                        barHeights.forEachIndexed { idx, baseH ->
                            val pulse = if (reducedMotion) 1f else 0.86f + 0.14f * sin(animPhase + idx * 0.9f)
                            val bh = size.height * baseH * pulse
                            val x = slot * idx + (slot - barW) / 2f
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = if (idx == 3) listOf(IncomeEmerald, Color(0xFF059669))
                                    else listOf(BluePrimary, BluePrimaryDark)
                                ),
                                topLeft = Offset(x, size.height - bh),
                                size = Size(barW, bh),
                                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                            )
                        }
                    }
                }
            }
            else -> {
                val progress = if (reducedMotion) 0.75f else 0.68f + 0.14f * (0.5f + 0.5f * sin(animPhase))
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(164.dp)) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxSize(),
                        strokeWidth = 12.dp,
                        color = IncomeEmerald,
                        trackColor = BlueSecondary,
                        strokeCap = StrokeCap.Round
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Rounded.Savings,
                            contentDescription = "Savings Goal",
                            tint = BluePrimary,
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.headlineSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = IncomeEmerald
                        )
                        Text("Goal Milestone", style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                    }
                }
            }
        }
    }
}
