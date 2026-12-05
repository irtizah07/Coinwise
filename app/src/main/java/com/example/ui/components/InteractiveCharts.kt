package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.CategorySlice
import com.example.domain.CurrencyFormatter
import com.example.domain.PeriodBarPoint
import com.example.domain.TrendPoint
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.LocalCoinwiseMetrics
import com.example.ui.theme.MonoFontFamily
import kotlin.math.atan2
import kotlin.math.hypot

@Composable
fun ChartEmptyState(message: String, modifier: Modifier = Modifier) {
    val ext = LocalCoinwiseColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = ext.subtleSurface,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.BarChart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = ext.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IncomeVsExpenseBarChart(
    data: List<PeriodBarPoint>,
    currencyCode: String,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty() || data.all { it.incomeMinor == 0L && it.expenseMinor == 0L }) {
        ChartEmptyState("Add income or expense entries to compare cash flow.", modifier)
        return
    }
    val ext = LocalCoinwiseColors.current
    val animProgress = remember(data) { Animatable(0f) }
    LaunchedEffect(data) {
        animProgress.snapTo(0f)
        animProgress.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
    }
    var selectedIndex by remember(data) { mutableIntStateOf(data.lastIndex.coerceAtLeast(0)) }
    val selected = data.getOrNull(selectedIndex)
    val maxVal = data.maxOf { maxOf(it.incomeMinor, it.expenseMinor) }.coerceAtLeast(1L).toFloat()

    Column(modifier = modifier.fillMaxWidth()) {
        if (selected != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ext.subtleSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = selected.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "In ${CurrencyFormatter.formatMinorCompact(selected.incomeMinor, currencyCode)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = MonoFontFamily,
                            color = ext.income,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "Out ${CurrencyFormatter.formatMinorCompact(selected.expenseMinor, currencyCode)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = MonoFontFamily,
                            color = ext.expense,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        val highlightColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .pointerInput(data) {
                    detectTapGestures { offset ->
                        if (data.isNotEmpty()) {
                            val slotW = size.width.toFloat() / data.size
                            val idx = (offset.x / slotW).toInt().coerceIn(0, data.lastIndex)
                            selectedIndex = idx
                        }
                    }
                }
        ) {
            val slotW = size.width / data.size
            val barW = (slotW * 0.26f).coerceIn(8.dp.toPx(), 20.dp.toPx())
            val gap = 4.dp.toPx()
            val topPad = 8.dp.toPx()
            val chartH = size.height - topPad - 6.dp.toPx()

            // Horizontal dashed guide lines
            for (i in 1..3) {
                val y = topPad + chartH * (1f - i / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                )
            }

            data.forEachIndexed { idx, pt ->
                val centerX = slotW * idx + slotW / 2f
                if (idx == selectedIndex) {
                    drawRoundRect(
                        color = highlightColor,
                        topLeft = Offset(slotW * idx + 4.dp.toPx(), 0f),
                        size = Size(slotW - 8.dp.toPx(), size.height),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )
                }
                val inH = (pt.incomeMinor.toFloat() / maxVal) * chartH * animProgress.value
                val outH = (pt.expenseMinor.toFloat() / maxVal) * chartH * animProgress.value

                if (inH > 0f) {
                    drawRoundRect(
                        color = ext.income,
                        topLeft = Offset(centerX - barW - gap / 2f, topPad + chartH - inH),
                        size = Size(barW, inH),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )
                }
                if (outH > 0f) {
                    drawRoundRect(
                        color = ext.expense,
                        topLeft = Offset(centerX + gap / 2f, topPad + chartH - outH),
                        size = Size(barW, outH),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            data.forEachIndexed { idx, pt ->
                Text(
                    text = pt.label,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedIndex = idx }
                        .padding(vertical = 4.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (idx == selectedIndex) FontWeight.Bold else FontWeight.Normal,
                    color = if (idx == selectedIndex) MaterialTheme.colorScheme.primary else ext.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ExpenseDonutChart(
    slices: List<CategorySlice>,
    currencyCode: String,
    modifier: Modifier = Modifier
) {
    if (slices.isEmpty()) {
        ChartEmptyState("No expense breakdown available for this period yet.", modifier)
        return
    }
    val ext = LocalCoinwiseColors.current
    val metrics = LocalCoinwiseMetrics.current
    val donutSize = when {
        metrics.isNarrowMobile -> 166.dp
        metrics.isWideLayout -> 204.dp
        else -> 190.dp
    }
    val anim = remember(slices) { Animatable(0f) }
    LaunchedEffect(slices) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
    }
    var selectedIdx by remember(slices) { mutableIntStateOf(0) }
    val activeSlice = slices.getOrNull(selectedIdx) ?: slices.first()
    val totalMinor = slices.sumOf { it.amountMinor }

    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(donutSize),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(slices) {
                        detectTapGestures { offset ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val dx = offset.x - cx
                            val dy = offset.y - cy
                            val dist = hypot(dx, dy)
                            val outerR = minOf(size.width, size.height) / 2f
                            if (dist in outerR * 0.42f..outerR) {
                                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                angle = (angle + 90f + 360f) % 360f
                                var acc = 0f
                                slices.forEachIndexed { i, s ->
                                    val sweep = (s.percentage / 100f) * 360f
                                    if (angle in acc..(acc + sweep)) {
                                        selectedIdx = i
                                        return@detectTapGestures
                                    }
                                    acc += sweep
                                }
                            }
                        }
                    }
            ) {
                val baseStroke = 26.dp.toPx()
                val pad = 16.dp.toPx()
                val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
                var startAngle = -90f
                slices.forEachIndexed { idx, slice ->
                    val sweep = (slice.percentage / 100f) * 360f * anim.value
                    val isSelected = idx == selectedIdx
                    val strokeW = if (isSelected) baseStroke + 6.dp.toPx() else baseStroke
                    val color = Color(slice.colorHex)
                    if (sweep > 1.5f) {
                        drawArc(
                            color = color,
                            startAngle = startAngle,
                            sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                        )
                    }
                    startAngle += sweep
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = activeSlice.categoryName,
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = CurrencyFormatter.formatMinorCompact(activeSlice.amountMinor, currencyCode),
                    style = if (metrics.isNarrowMobile) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${activeSlice.percentage.toInt()}% of ${CurrencyFormatter.formatMinorCompact(totalMinor, currencyCode)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(activeSlice.colorHex),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            slices.take(6).forEachIndexed { idx, slice ->
                val selected = idx == selectedIdx
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) ext.subtleSurface else Color.Transparent)
                        .clickable { selectedIdx = idx }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(slice.colorHex))
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = slice.categoryName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${slice.percentage.toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.textSecondary,
                        modifier = Modifier.padding(end = 10.dp),
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = CurrencyFormatter.formatMinor(slice.amountMinor, currencyCode),
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrendLineChart(
    points: List<TrendPoint>,
    lineColor: Color,
    currencyCode: String,
    emptyMessage: String = "Not enough data to draw trend yet.",
    modifier: Modifier = Modifier
) {
    if (points.isEmpty() || points.all { it.amountMinor == 0L }) {
        ChartEmptyState(emptyMessage, modifier)
        return
    }
    val ext = LocalCoinwiseColors.current
    val anim = remember(points) { Animatable(0f) }
    LaunchedEffect(points) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
    }
    var selectedIdx by remember(points) { mutableIntStateOf(points.lastIndex.coerceAtLeast(0)) }
    val active = points.getOrNull(selectedIdx)
    val maxVal = points.maxOf { it.amountMinor }.coerceAtLeast(1L).toFloat()
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val dotCenterBg = MaterialTheme.colorScheme.surface

    Column(modifier = modifier.fillMaxWidth()) {
        if (active != null) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Selected: ${active.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.textSecondary
                )
                Text(
                    text = CurrencyFormatter.formatMinor(active.amountMinor, currencyCode),
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = lineColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Spacer(Modifier.height(10.dp))
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        if (points.size > 1) {
                            val step = size.width.toFloat() / (points.size - 1)
                            val idx = ((offset.x + step / 2f) / step).toInt().coerceIn(0, points.lastIndex)
                            selectedIdx = idx
                        }
                    }
                }
        ) {
            val hPad = 14.dp.toPx()
            val vPad = 14.dp.toPx()
            val usableW = (size.width - hPad * 2).coerceAtLeast(1f)
            val usableH = (size.height - vPad * 2).coerceAtLeast(1f)

            for (i in 0..2) {
                val y = vPad + usableH * (i / 2f)
                drawLine(
                    color = gridColor,
                    start = Offset(hPad, y),
                    end = Offset(size.width - hPad, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                )
            }

            val coords = points.mapIndexed { idx, pt ->
                val x = if (points.size == 1) size.width / 2f
                else hPad + usableW * (idx.toFloat() / (points.size - 1))
                val normY = (pt.amountMinor.toFloat() / maxVal) * anim.value
                val y = vPad + usableH * (1f - normY)
                Offset(x, y)
            }

            if (coords.size >= 2) {
                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        val prev = coords[i - 1]
                        val curr = coords[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, vPad + usableH)
                    lineTo(coords.first().x, vPad + usableH)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent),
                        startY = vPad,
                        endY = vPad + usableH
                    )
                )

                if (ext.isNeonEnabled) {
                    drawPath(
                        path = linePath,
                        color = lineColor.copy(alpha = 0.35f),
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            coords.forEachIndexed { idx, c ->
                val isSelected = idx == selectedIdx
                if (isSelected && ext.isNeonEnabled) {
                    drawCircle(
                        color = lineColor.copy(alpha = 0.35f),
                        radius = 12.dp.toPx(),
                        center = c
                    )
                }
                drawCircle(
                    color = lineColor,
                    radius = if (isSelected) 6.dp.toPx() else 4.dp.toPx(),
                    center = c
                )
                drawCircle(
                    color = dotCenterBg,
                    radius = if (isSelected) 3.dp.toPx() else 2.dp.toPx(),
                    center = c
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEachIndexed { idx, pt ->
                Text(
                    text = pt.label,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedIdx = idx }
                        .padding(vertical = 4.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (idx == selectedIdx) FontWeight.Bold else FontWeight.Normal,
                    color = if (idx == selectedIdx) lineColor else ext.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SingleMetricBarChart(
    points: List<TrendPoint>,
    barColor: Color,
    currencyCode: String,
    emptyMessage: String = "No spending recorded yet.",
    modifier: Modifier = Modifier
) {
    if (points.isEmpty() || points.all { it.amountMinor == 0L }) {
        ChartEmptyState(emptyMessage, modifier)
        return
    }
    val ext = LocalCoinwiseColors.current
    val anim = remember(points) { Animatable(0f) }
    LaunchedEffect(points) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
    }
    var selectedIdx by remember(points) { mutableIntStateOf(points.lastIndex.coerceAtLeast(0)) }
    val selected = points.getOrNull(selectedIdx)
    val maxVal = points.maxOf { it.amountMinor }.coerceAtLeast(1L).toFloat()

    Column(modifier = modifier.fillMaxWidth()) {
        if (selected != null) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Day ${selected.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.textSecondary
                )
                Text(
                    text = CurrencyFormatter.formatMinor(selected.amountMinor, currencyCode),
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = barColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Spacer(Modifier.height(10.dp))
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        if (points.isNotEmpty()) {
                            val slot = size.width.toFloat() / points.size
                            selectedIdx = (offset.x / slot).toInt().coerceIn(0, points.lastIndex)
                        }
                    }
                }
        ) {
            val slot = size.width / points.size
            val barW = (slot * 0.48f).coerceIn(10.dp.toPx(), 26.dp.toPx())
            val chartH = size.height - 8.dp.toPx()

            points.forEachIndexed { idx, pt ->
                val h = (pt.amountMinor.toFloat() / maxVal) * chartH * anim.value
                val x = slot * idx + (slot - barW) / 2f
                val y = size.height - h
                val isSelected = idx == selectedIdx
                if (h > 0f) {
                    drawRoundRect(
                        color = if (isSelected) barColor else barColor.copy(alpha = 0.45f),
                        topLeft = Offset(x, y),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                } else {
                    drawRoundRect(
                        color = ext.subtleSurface,
                        topLeft = Offset(x, size.height - 4.dp.toPx()),
                        size = Size(barW, 4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEachIndexed { idx, pt ->
                Text(
                    text = pt.label,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedIdx = idx }
                        .padding(vertical = 4.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (idx == selectedIdx) FontWeight.Bold else FontWeight.Normal,
                    color = if (idx == selectedIdx) barColor else ext.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
