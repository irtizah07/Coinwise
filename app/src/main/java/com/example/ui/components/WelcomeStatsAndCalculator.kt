package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BluePrimaryDark
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.ChartPalette
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.MonoFontFamily
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

enum class DemoStatsPeriod(val label: String) {
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly")
}

private data class DemoBarSlot(val label: String, val income: Int, val expense: Int)
private data class DemoCategorySlice(val name: String, val amount: Int, val color: Color)
private data class DemoStatsBundle(
    val bars: List<DemoBarSlot>,
    val categories: List<DemoCategorySlice>,
    val trendPoints: List<Pair<String, Int>>,
    val savingsTarget: Int,
    val savingsCurrent: Int,
    val insights: List<String>
)

private fun demoStatsFor(period: DemoStatsPeriod): DemoStatsBundle = when (period) {
    DemoStatsPeriod.WEEKLY -> DemoStatsBundle(
        bars = listOf(
            DemoBarSlot("Mon", 1200, 520),
            DemoBarSlot("Tue", 0, 890),
            DemoBarSlot("Wed", 2500, 640),
            DemoBarSlot("Thu", 0, 1120),
            DemoBarSlot("Fri", 3200, 1450),
            DemoBarSlot("Sat", 800, 1680),
            DemoBarSlot("Sun", 0, 590)
        ),
        categories = listOf(
            DemoCategorySlice("Food", 2650, ChartPalette[0]),
            DemoCategorySlice("Transport", 1320, ChartPalette[1]),
            DemoCategorySlice("Shopping", 1740, ChartPalette[2]),
            DemoCategorySlice("Bills", 1180, ChartPalette[4])
        ),
        trendPoints = listOf("Mon" to 520, "Tue" to 890, "Wed" to 640, "Thu" to 1120, "Fri" to 1450, "Sat" to 1680, "Sun" to 590),
        savingsTarget = 5000,
        savingsCurrent = 3900,
        insights = listOf(
            "Food accounted for 38% of demo weekly outflow — mostly Fri & Sat dining.",
            "Mid-week spending dipped 24% compared to the weekend average."
        )
    )
    DemoStatsPeriod.MONTHLY -> DemoStatsBundle(
        bars = listOf(
            DemoBarSlot("W1", 25000, 3200),
            DemoBarSlot("W2", 4200, 2950),
            DemoBarSlot("W3", 6800, 3800),
            DemoBarSlot("W4", 3500, 2450)
        ),
        categories = listOf(
            DemoCategorySlice("Food", 4400, ChartPalette[0]),
            DemoCategorySlice("Housing", 3900, ChartPalette[1]),
            DemoCategorySlice("Transport", 1850, ChartPalette[2]),
            DemoCategorySlice("Leisure", 2250, ChartPalette[3])
        ),
        trendPoints = listOf("W1" to 3200, "W2" to 2950, "W3" to 3800, "W4" to 2450),
        savingsTarget = 20000,
        savingsCurrent = 15000,
        insights = listOf(
            "Monthly savings rate reached 68% of demo target (₹15,000 of ₹20,000).",
            "Week 4 expenses stayed 35% below Week 3, boosting net cash flow."
        )
    )
    DemoStatsPeriod.YEARLY -> DemoStatsBundle(
        bars = listOf(
            DemoBarSlot("Q1", 112000, 44000),
            DemoBarSlot("Q2", 124000, 48500),
            DemoBarSlot("Q3", 118000, 41200),
            DemoBarSlot("Q4", 136000, 52300)
        ),
        categories = listOf(
            DemoCategorySlice("Housing", 72000, ChartPalette[0]),
            DemoCategorySlice("Food", 51000, ChartPalette[1]),
            DemoCategorySlice("Travel", 36000, ChartPalette[2]),
            DemoCategorySlice("Utilities", 27000, ChartPalette[5])
        ),
        trendPoints = listOf("Q1" to 44000, "Q2" to 48500, "Q3" to 41200, "Q4" to 52300),
        savingsTarget = 240000,
        savingsCurrent = 196000,
        insights = listOf(
            "Consistent quarterly savings kept yearly reserves 81% funded.",
            "Housing and Food represent 66% of demo annual expenditure."
        )
    )
}

private fun formatInr(amount: Long): String {
    val nf = NumberFormat.getIntegerInstance(Locale("en", "IN"))
    return "₹${nf.format(amount)}"
}

/**
 * Interactive Statistics Preview Section ("Your Money, Made Visual.") using DEMO DATA.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveStatsPreviewSection(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    var selectedPeriod by remember { mutableStateOf(DemoStatsPeriod.MONTHLY) }
    val bundle = remember(selectedPeriod) { demoStatsFor(selectedPeriod) }
    var selectedBarIndex by remember(selectedPeriod) { mutableIntStateOf(0) }
    var selectedSliceIndex by remember(selectedPeriod) { mutableIntStateOf(0) }
    var selectedTrendIndex by remember(selectedPeriod) { mutableIntStateOf(0) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Your Money, Made Visual.",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Explore interactive sample charts — switch timeframes or tap segments to inspect values.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.textSecondary
                )
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = BlueSecondary.copy(alpha = if (ext.isDark) 0.25f else 0.75f)
            ) {
                Text(
                    text = "DEMO DATA",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (ext.isDark) Color(0xFF93C5FD) else BluePrimaryDark,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Period Switcher
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DemoStatsPeriod.entries.forEach { period ->
                FilterChip(
                    selected = selectedPeriod == period,
                    onClick = { selectedPeriod = period },
                    label = { Text(period.label, fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.testTag("stats_preview_period_${period.name.lowercase()}")
                )
            }
        }

        AnimatedContent(
            targetState = bundle,
            transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
            label = "statsPreviewBundle"
        ) { data ->
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 760.dp

                val barChartCard: @Composable (Modifier) -> Unit = { m ->
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.glassBorder),
                        shadowElevation = 4.dp,
                        modifier = m.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Income vs Expense", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                val activeSlot = data.bars[selectedBarIndex.coerceIn(0, data.bars.lastIndex)]
                                Text(
                                    text = "${activeSlot.label}: +${formatInr(activeSlot.income.toLong())} / -${formatInr(activeSlot.expense.toLong())}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily,
                                    color = BluePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            val maxVal = data.bars.maxOf { maxOf(it.income, it.expense) }.coerceAtLeast(1).toFloat()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(132.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                data.bars.forEachIndexed { idx, slot ->
                                    val selected = idx == selectedBarIndex
                                    val incRatio by animateFloatAsState(
                                        targetValue = (slot.income / maxVal).coerceIn(0.04f, 1f),
                                        animationSpec = tween(if (reducedMotion) 0 else 500),
                                        label = "incBar$idx"
                                    )
                                    val expRatio by animateFloatAsState(
                                        targetValue = (slot.expense / maxVal).coerceIn(0.04f, 1f),
                                        animationSpec = tween(if (reducedMotion) 0 else 500),
                                        label = "expBar$idx"
                                    )
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (selected) ext.subtleSurface else Color.Transparent)
                                            .clickable { selectedBarIndex = idx }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                            .semantics {
                                                contentDescription = "${slot.label} income ${slot.income} expense ${slot.expense}"
                                            }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.Bottom,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            modifier = Modifier.height(92.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(10.dp)
                                                    .height((88f * incRatio).dp)
                                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                    .background(IncomeEmerald)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .width(10.dp)
                                                    .height((88f * expRatio).dp)
                                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                    .background(ExpenseCoral)
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = slot.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selected) BluePrimary else ext.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                val donutChartCard: @Composable (Modifier) -> Unit = { m ->
                    val total = data.categories.sumOf { it.amount }.coerceAtLeast(1)
                    val activeSlice = data.categories[selectedSliceIndex.coerceIn(0, data.categories.lastIndex)]
                    val pct = ((activeSlice.amount.toFloat() / total) * 100).toInt()

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.glassBorder),
                        shadowElevation = 4.dp,
                        modifier = m.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Expense Distribution", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${activeSlice.name}: ${formatInr(activeSlice.amount.toLong())} ($pct%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = activeSlice.color
                                )
                            }

                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val stackDonut = maxWidth < 290.dp
                                val donutSize = if (maxWidth < 330.dp) 96.dp else 112.dp

                                val donutBox: @Composable () -> Unit = {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(donutSize)) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            var start = -90f
                                            data.categories.forEachIndexed { idx, slice ->
                                                val sweep = (slice.amount.toFloat() / total) * 360f
                                                val strokeW = if (idx == selectedSliceIndex) 18.dp.toPx() else 13.dp.toPx()
                                                drawArc(
                                                    color = slice.color,
                                                    startAngle = start + 2f,
                                                    sweepAngle = (sweep - 4f).coerceAtLeast(4f),
                                                    useCenter = false,
                                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                                )
                                                start += sweep
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 14.dp)) {
                                            Text("$pct%", style = MaterialTheme.typography.titleMedium, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
                                            Text(
                                                activeSlice.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                val legendColumn: @Composable (Modifier) -> Unit = { legMod ->
                                    Column(
                                        modifier = legMod,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        data.categories.forEachIndexed { idx, slice ->
                                            val isSelected = idx == selectedSliceIndex
                                            val slicePct = ((slice.amount.toFloat() / total) * 100).toInt()
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isSelected) slice.color.copy(alpha = 0.14f) else Color.Transparent,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { selectedSliceIndex = idx }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(8.dp)
                                                                .clip(CircleShape)
                                                                .background(slice.color)
                                                        )
                                                        Spacer(Modifier.width(6.dp))
                                                        Text(
                                                            slice.name,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("$slicePct%", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = ext.textSecondary)
                                                }
                                            }
                                        }
                                    }
                                }

                                if (stackDonut) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        donutBox()
                                        legendColumn(Modifier.fillMaxWidth())
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        donutBox()
                                        legendColumn(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                val spendingAndSavingsCard: @Composable (Modifier) -> Unit = { m ->
                    val ratio = (data.savingsCurrent.toFloat() / data.savingsTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val animRatio by animateFloatAsState(
                        targetValue = ratio,
                        animationSpec = tween(if (reducedMotion) 0 else 700, easing = FastOutSlowInEasing),
                        label = "demoSavRing"
                    )
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.glassBorder),
                        shadowElevation = 4.dp,
                        modifier = m.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Spending Trend & Savings", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                val pt = data.trendPoints[selectedTrendIndex.coerceIn(0, data.trendPoints.lastIndex)]
                                Text(
                                    text = "${pt.first}: ${formatInr(pt.second.toLong())}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily,
                                    color = IncomeEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Interactive Trend Curve
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                            ) {
                                val maxV = data.trendPoints.maxOf { it.second }.coerceAtLeast(1).toFloat()
                                val stepX = size.width / (data.trendPoints.size - 1).coerceAtLeast(1)
                                val pts = data.trendPoints.mapIndexed { i, (_, v) ->
                                    Offset(
                                        x = i * stepX,
                                        y = size.height - (v / maxV) * (size.height - 16.dp.toPx()) - 8.dp.toPx()
                                    )
                                }
                                val path = Path().apply {
                                    moveTo(pts.first().x, pts.first().y)
                                    for (i in 1 until pts.size) {
                                        val p0 = pts[i - 1]
                                        val p1 = pts[i]
                                        val mx = (p0.x + p1.x) / 2f
                                        cubicTo(mx, p0.y, mx, p1.y, p1.x, p1.y)
                                    }
                                }
                                drawPath(path = path, color = BluePrimary, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                                pts.forEachIndexed { idx, pt ->
                                    drawCircle(
                                        color = if (idx == selectedTrendIndex) IncomeEmerald else BluePrimary,
                                        radius = if (idx == selectedTrendIndex) 6.dp.toPx() else 3.5.dp.toPx(),
                                        center = pt
                                    )
                                }
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                data.trendPoints.forEachIndexed { idx, (lbl, _) ->
                                    val active = idx == selectedTrendIndex
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (active) BluePrimary else ext.subtleSurface,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { selectedTrendIndex = idx }
                                    ) {
                                        Text(
                                            text = lbl,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (active) Color.White else ext.textSecondary,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            // Savings Progress Indicator
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(54.dp)) {
                                    CircularProgressIndicator(
                                        progress = { animRatio },
                                        modifier = Modifier.fillMaxSize(),
                                        strokeWidth = 6.dp,
                                        color = IncomeEmerald,
                                        trackColor = BlueSecondary,
                                        strokeCap = StrokeCap.Round
                                    )
                                    Text(
                                        text = "${(animRatio * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = IncomeEmerald
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Savings Milestone (Demo)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${formatInr(data.savingsCurrent.toLong())} of ${formatInr(data.savingsTarget.toLong())} saved",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = MonoFontFamily,
                                        color = ext.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                val insightsCard: @Composable (Modifier) -> Unit = { m ->
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = BlueSecondary.copy(alpha = if (ext.isDark) 0.16f else 0.45f),
                        border = BorderStroke(1.dp, ext.glassBorder),
                        modifier = m.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sample Financial Insights", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            data.insights.forEach { line ->
                                Text("• $line", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground)
                            }
                        }
                    }
                }

                if (isWide) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Box(Modifier.weight(1f)) { barChartCard(Modifier) }
                            Box(Modifier.weight(1f)) { donutChartCard(Modifier) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Box(Modifier.weight(1.2f)) { spendingAndSavingsCard(Modifier) }
                            Box(Modifier.weight(0.8f)) { insightsCard(Modifier) }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        barChartCard(Modifier)
                        donutChartCard(Modifier)
                        spendingAndSavingsCard(Modifier)
                        insightsCard(Modifier)
                    }
                }
            }
        }
    }
}

data class SimpleSavingsResult(
    val weeklyAmount: Long,
    val months: Int,
    val monthlySavings: Long,
    val yearlySavings: Long,
    val totalSavings: Long
)

/**
 * Pure local savings calculator using simple deposit math (52 weeks/year) without
 * assuming any investment returns or guaranteed growth.
 */
fun calculateSimpleSavings(weeklyAmount: Long, months: Int): SimpleSavingsResult {
    val safeWeekly = weeklyAmount.coerceAtLeast(0L)
    val safeMonths = months.coerceIn(1, 120)
    val yearly = safeWeekly * 52L
    val monthly = (yearly / 12.0).roundToLong()
    val total = ((safeWeekly * safeMonths * 52.0) / 12.0).roundToLong()
    return SimpleSavingsResult(
        weeklyAmount = safeWeekly,
        months = safeMonths,
        monthlySavings = monthly,
        yearlySavings = yearly,
        totalSavings = total
    )
}

/**
 * Interactive Savings Calculator: "Small Savings. Big Possibilities."
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FinancialGrowthCalculatorSection(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    var weeklySlider by remember { mutableFloatStateOf(500f) }
    var weeklyText by remember { mutableStateOf("500") }
    var monthsSlider by remember { mutableFloatStateOf(12f) }
    var monthsText by remember { mutableStateOf("12") }

    val weeklyAmount = weeklyText.toLongOrNull()?.coerceIn(0L, 100_000L) ?: weeklySlider.roundToLong()
    val months = monthsText.toIntOrNull()?.coerceIn(1, 120) ?: monthsSlider.toInt().coerceIn(1, 120)
    val calc = remember(weeklyAmount, months) { calculateSimpleSavings(weeklyAmount, months) }

    val animTotal by animateIntAsState(
        targetValue = calc.totalSavings.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
        animationSpec = tween(if (reducedMotion) 0 else 420, easing = FastOutSlowInEasing),
        label = "calcTotal"
    )
    val animMonthly by animateIntAsState(
        targetValue = calc.monthlySavings.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
        animationSpec = tween(if (reducedMotion) 0 else 420, easing = FastOutSlowInEasing),
        label = "calcMonthly"
    )
    val animYearly by animateIntAsState(
        targetValue = calc.yearlySavings.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
        animationSpec = tween(if (reducedMotion) 0 else 420, easing = FastOutSlowInEasing),
        label = "calcYearly"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Calculate, contentDescription = null, tint = BluePrimary)
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Small Savings. Big Possibilities.",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = "See how small, steady weekly habits add up over time — calculated locally with simple savings math.",
            style = MaterialTheme.typography.bodyMedium,
            color = ext.textSecondary
        )

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.glassBorder),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            BoxWithConstraints(modifier = Modifier.padding(18.dp)) {
                val isWide = maxWidth >= 700.dp

                val inputsColumn: @Composable (Modifier) -> Unit = { m ->
                    Column(modifier = m, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Weekly Amount
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Weekly Savings", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${formatInr(weeklyAmount)}/week",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontFamily = MonoFontFamily,
                                    color = BluePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedTextField(
                                value = weeklyText,
                                onValueChange = { input ->
                                    val digits = input.filter { it.isDigit() }.take(6)
                                    weeklyText = digits
                                    digits.toFloatOrNull()?.let {
                                        weeklySlider = it.coerceIn(100f, 10000f)
                                    }
                                },
                                label = { Text("Amount saved per week (₹)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("calculator_weekly_input")
                            )
                            Slider(
                                value = weeklySlider,
                                onValueChange = {
                                    val rounded = ((it / 50f).toInt() * 50).coerceIn(100, 10000)
                                    weeklySlider = rounded.toFloat()
                                    weeklyText = rounded.toString()
                                },
                                valueRange = 100f..10000f,
                                colors = SliderDefaults.colors(thumbColor = BluePrimary, activeTrackColor = BluePrimary)
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(250, 500, 1000, 2500).forEach { preset ->
                                    FilterChip(
                                        selected = weeklyAmount == preset.toLong(),
                                        onClick = {
                                            weeklyText = preset.toString()
                                            weeklySlider = preset.toFloat()
                                        },
                                        label = { Text(formatInr(preset.toLong())) }
                                    )
                                }
                            }
                        }

                        // Duration in Months
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Duration", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "$months ${if (months == 1) "month" else "months"}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontFamily = MonoFontFamily,
                                    color = IncomeEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedTextField(
                                value = monthsText,
                                onValueChange = { input ->
                                    val digits = input.filter { it.isDigit() }.take(3)
                                    monthsText = digits
                                    digits.toFloatOrNull()?.let {
                                        monthsSlider = it.coerceIn(1f, 60f)
                                    }
                                },
                                label = { Text("Duration in months (1–120)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("calculator_months_input")
                            )
                            Slider(
                                value = monthsSlider,
                                onValueChange = {
                                    val mVal = it.toInt().coerceIn(1, 60)
                                    monthsSlider = mVal.toFloat()
                                    monthsText = mVal.toString()
                                },
                                valueRange = 1f..60f,
                                colors = SliderDefaults.colors(thumbColor = IncomeEmerald, activeTrackColor = IncomeEmerald)
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(3, 6, 12, 24, 36).forEach { mPreset ->
                                    FilterChip(
                                        selected = months == mPreset,
                                        onClick = {
                                            monthsText = mPreset.toString()
                                            monthsSlider = mPreset.toFloat()
                                        },
                                        label = { Text("${mPreset}m") }
                                    )
                                }
                            }
                        }
                    }
                }

                val resultsColumn: @Composable (Modifier) -> Unit = { m ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = BluePrimary.copy(alpha = if (ext.isDark) 0.18f else 0.06f),
                        border = BorderStroke(1.dp, BluePrimary.copy(alpha = 0.25f)),
                        modifier = m.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = CircleShape, color = IncomeEmerald.copy(alpha = 0.16f), modifier = Modifier.size(34.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Savings, contentDescription = null, tint = IncomeEmerald, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Text("Projected Total Savings", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }

                            Text(
                                text = formatInr(animTotal.toLong()),
                                style = MaterialTheme.typography.displaySmall,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = IncomeEmerald,
                                modifier = Modifier.testTag("calculator_total_output")
                            )

                            val progressFill = (calc.totalSavings / 150_000f).coerceIn(0.08f, 1f)
                            LinearProgressIndicator(
                                progress = { progressFill },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(CircleShape),
                                color = IncomeEmerald,
                                trackColor = BlueSecondary
                            )

                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val stackSummary = maxWidth < 260.dp
                                val monthlyTile: @Composable (Modifier) -> Unit = { mTile ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = mTile
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Monthly Savings", style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = formatInr(animMonthly.toLong()),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = BluePrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                val yearlyTile: @Composable (Modifier) -> Unit = { yTile ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = yTile
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = if (months >= 12) "Yearly Savings" else "Est. 1-Year Pace",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.textSecondary
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = formatInr(animYearly.toLong()),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (stackSummary) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        monthlyTile(Modifier.fillMaxWidth())
                                        yearlyTile(Modifier.fillMaxWidth())
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        monthlyTile(Modifier.weight(1f))
                                        yearlyTile(Modifier.weight(1f))
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = ext.textSecondary, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Simple local deposit calculation (52 weeks/year). No investment returns or market growth assumed.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.textSecondary
                                )
                            }
                        }
                    }
                }

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        inputsColumn(Modifier.weight(1.05f))
                        resultsColumn(Modifier.weight(0.95f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        inputsColumn(Modifier.fillMaxWidth())
                        resultsColumn(Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}
