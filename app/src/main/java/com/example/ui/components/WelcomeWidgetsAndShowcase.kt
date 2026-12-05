package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BluePrimaryDark
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.CoinwiseThemeMode
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkPrimary
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.GreenBackground
import com.example.ui.theme.GreenPrimary
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.WhiteBackground
import com.example.ui.theme.WhitePrimary
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

data class WelcomeFeatureDetail(
    val title: String,
    val subtitle: String,
    val detail: String,
    val icon: ImageVector,
    val accent: Color
)

private fun formatDemoInr(value: Int): String {
    val formatter = NumberFormat.getIntegerInstance(Locale("en", "IN"))
    return "₹${formatter.format(value)}"
}

@Composable
private fun DemoBadge(modifier: Modifier = Modifier) {
    val ext = LocalCoinwiseColors.current
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Text(
            text = "DEMO",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (ext.isDark) Color(0xFF93C5FD) else MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun InteractiveGlassWidgetCard(
    onClick: () -> Unit,
    contentDesc: String,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable () -> Unit
) {
    val ext = LocalCoinwiseColors.current
    val interaction = remember { MutableInteractionSource() }
    val isHovered by interaction.collectIsHoveredAsState()
    val isPressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.97f
            isHovered -> 1.02f
            else -> 1f
        },
        animationSpec = spring(stiffness = 460f),
        label = "widgetScale"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isHovered) 12.dp else 5.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = accentColor.copy(alpha = 0.14f),
                spotColor = accentColor.copy(alpha = 0.18f)
            )
            .clip(RoundedCornerShape(20.dp))
            .hoverable(interaction)
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(),
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = contentDesc },
        shape = RoundedCornerShape(20.dp),
        color = ext.glassSurface.copy(alpha = 0.94f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isHovered) accentColor.copy(alpha = 0.65f) else ext.glassBorder
        )
    ) {
        Box(modifier = Modifier.padding(14.dp)) {
            content()
        }
    }
}

/**
 * 5 Interactive DEMO Financial Widgets:
 * Income Card (+₹25,000 animated counter), Expense Card (-₹8,500),
 * Savings Card (₹15,000 / ₹20,000), Weekly Spending Graph (tappable points),
 * and Budget Card (₹11,500 remaining).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FloatingFinancialWidgetsSection(
    reducedMotion: Boolean,
    onWidgetSelected: (WelcomeFeatureDetail) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    var started by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) {
            delay(180)
            started = true
        }
    }

    val incomeCounter by animateIntAsState(
        targetValue = if (started) 25000 else 0,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 1100, easing = FastOutSlowInEasing),
        label = "demoIncome"
    )
    val expenseCounter by animateIntAsState(
        targetValue = if (started) 8500 else 0,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 1000, easing = FastOutSlowInEasing),
        label = "demoExpense"
    )
    val savingsProgress by animateFloatAsState(
        targetValue = if (started) 0.75f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 1100, easing = FastOutSlowInEasing),
        label = "demoSavingsProg"
    )
    val budgetRemainingRatio by animateFloatAsState(
        targetValue = if (started) 0.575f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 1100, easing = FastOutSlowInEasing),
        label = "demoBudgetProg"
    )

    val weekPoints = remember {
        listOf(
            "Mon" to 920,
            "Tue" to 1350,
            "Wed" to 740,
            "Thu" to 1680,
            "Fri" to 1120,
            "Sat" to 1890,
            "Sun" to 800
        )
    }
    var selectedDayIndex by remember { mutableIntStateOf(5) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Live Financial Snapshot",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = BlueSecondary.copy(alpha = if (ext.isDark) 0.2f else 0.7f)
            ) {
                Text(
                    text = "DEMO DATA • Tap any card",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (ext.isDark) Color(0xFF93C5FD) else BluePrimaryDark,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cols = when {
                maxWidth >= 900.dp -> 3
                maxWidth >= 540.dp -> 2
                else -> 1
            }

            val incomeCard: @Composable (Modifier) -> Unit = { m ->
                androidx.compose.animation.AnimatedVisibility(
                    visible = started,
                    enter = fadeIn(tween(380)) + slideInVertically(tween(380)) { 18 }
                ) {
                    InteractiveGlassWidgetCard(
                        modifier = m.testTag("demo_widget_income"),
                        accentColor = IncomeEmerald,
                        contentDesc = "Demo Monthly Income card: plus 25,000 rupees. Tap to learn more.",
                        onClick = {
                            onWidgetSelected(
                                WelcomeFeatureDetail(
                                    title = "Income Tracking",
                                    subtitle = "Salary, freelance & recurring inflows",
                                    detail = "Record salary, side-hustle payouts, and refunds in seconds. Coinwise calculates your real net balance locally without uploading a single figure.",
                                    icon = Icons.Rounded.ArrowDownward,
                                    accent = IncomeEmerald
                                )
                            )
                        }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Surface(shape = CircleShape, color = IncomeEmerald.copy(alpha = 0.16f), modifier = Modifier.size(32.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = IncomeEmerald, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text("Monthly Income", style = MaterialTheme.typography.labelLarge, color = ext.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Spacer(Modifier.width(6.dp))
                                DemoBadge()
                            }
                            Text(
                                text = "+${formatDemoInr(incomeCounter)}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = IncomeEmerald
                            )
                            Text("Green inflow indicator • Instant balance update", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                        }
                    }
                }
            }

            val expenseCard: @Composable (Modifier) -> Unit = { m ->
                androidx.compose.animation.AnimatedVisibility(
                    visible = started,
                    enter = fadeIn(tween(460)) + slideInVertically(tween(460)) { 22 }
                ) {
                    InteractiveGlassWidgetCard(
                        modifier = m.testTag("demo_widget_expense"),
                        accentColor = ExpenseCoral,
                        contentDesc = "Demo Monthly Expenses card: minus 8,500 rupees. Tap to learn more.",
                        onClick = {
                            onWidgetSelected(
                                WelcomeFeatureDetail(
                                    title = "Smart Expense Logging",
                                    subtitle = "Categories, payment methods & notes",
                                    detail = "Categorize food, transport, bills, and shopping with UPI, Card, Cash, or Bank labels. Filter and search years of records offline in milliseconds.",
                                    icon = Icons.Rounded.ArrowUpward,
                                    accent = ExpenseCoral
                                )
                            )
                        }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Surface(shape = CircleShape, color = ExpenseCoral.copy(alpha = 0.16f), modifier = Modifier.size(32.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = ExpenseCoral, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text("Monthly Expenses", style = MaterialTheme.typography.labelLarge, color = ext.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Spacer(Modifier.width(6.dp))
                                DemoBadge()
                            }
                            Text(
                                text = "-${formatDemoInr(expenseCounter)}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = ExpenseCoral
                            )
                            Text("Coral outflow indicator • Category breakdown", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                        }
                    }
                }
            }

            val savingsCard: @Composable (Modifier) -> Unit = { m ->
                InteractiveGlassWidgetCard(
                    modifier = m.testTag("demo_widget_savings"),
                    accentColor = BluePrimary,
                    contentDesc = "Demo Savings Goal card: 15,000 of 20,000 rupees saved. Tap to learn more.",
                    onClick = {
                        onWidgetSelected(
                            WelcomeFeatureDetail(
                                title = "Savings Goals",
                                subtitle = "Turn small deposits into big milestones",
                                detail = "Create dedicated goals like Emergency Fund or Travel, add contributions anytime, and watch your visual milestone meter grow.",
                                icon = Icons.Rounded.Savings,
                                accent = BluePrimary
                            )
                        )
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Surface(shape = CircleShape, color = BluePrimary.copy(alpha = 0.14f), modifier = Modifier.size(32.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Savings, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Text("Savings Goal", style = MaterialTheme.typography.labelLarge, color = ext.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(Modifier.width(6.dp))
                            DemoBadge()
                        }
                        Text(
                            text = "₹15,000 / ₹20,000",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                        LinearProgressIndicator(
                            progress = { savingsProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = IncomeEmerald,
                            trackColor = BlueSecondary
                        )
                        Text("${(savingsProgress * 100).toInt()}% reached • Emergency Fund", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                    }
                }
            }

            val budgetCard: @Composable (Modifier) -> Unit = { m ->
                InteractiveGlassWidgetCard(
                    modifier = m.testTag("demo_widget_budget"),
                    accentColor = BluePrimaryDark,
                    contentDesc = "Demo Monthly Budget card: 11,500 rupees remaining. Tap to learn more.",
                    onClick = {
                        onWidgetSelected(
                            WelcomeFeatureDetail(
                                title = "Monthly Budgets",
                                subtitle = "Proactive limits before overspending",
                                detail = "Assign monthly spending caps per category and get clear early warnings as you approach your chosen alert threshold.",
                                icon = Icons.Rounded.AccountBalanceWallet,
                                accent = BluePrimary
                            )
                        )
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Surface(shape = CircleShape, color = BluePrimary.copy(alpha = 0.14f), modifier = Modifier.size(32.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Text("Monthly Budget", style = MaterialTheme.typography.labelLarge, color = ext.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(Modifier.width(6.dp))
                            DemoBadge()
                        }
                        Text(
                            text = "₹11,500 left",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = BluePrimary
                        )
                        LinearProgressIndicator(
                            progress = { budgetRemainingRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = BluePrimary,
                            trackColor = BlueSecondary
                        )
                        Text("57.5% remaining of ₹20,000 cap", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                    }
                }
            }

            val spendingGraphCard: @Composable (Modifier) -> Unit = { m ->
                InteractiveGlassWidgetCard(
                    modifier = m.testTag("demo_widget_spending_graph"),
                    accentColor = BluePrimary,
                    contentDesc = "Demo Weekly Spending Graph. Tap day buttons or card to inspect.",
                    onClick = {
                        onWidgetSelected(
                            WelcomeFeatureDetail(
                                title = "Weekly Spending Trends",
                                subtitle = "Spot peak spending days at a glance",
                                detail = "Interactive charts let you tap any day or category to inspect exact totals and uncover habits effortlessly.",
                                icon = Icons.Rounded.TrendingUp,
                                accent = BluePrimary
                            )
                        )
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Weekly Spending", style = MaterialTheme.typography.labelLarge, color = ext.textSecondary)
                                val (dayLabel, dayVal) = weekPoints[selectedDayIndex]
                                Text(
                                    text = "$dayLabel: ${formatDemoInr(dayVal)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = BluePrimary
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            DemoBadge()
                        }

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                        ) {
                            val maxVal = 2000f
                            val stepX = size.width / (weekPoints.size - 1).coerceAtLeast(1)
                            val pts = weekPoints.mapIndexed { idx, (_, v) ->
                                Offset(
                                    x = idx * stepX,
                                    y = size.height - (v / maxVal) * (size.height - 14.dp.toPx()) - 7.dp.toPx()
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
                            drawPath(
                                path = path,
                                color = BluePrimary,
                                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                            pts.forEachIndexed { idx, pt ->
                                val active = idx == selectedDayIndex
                                drawCircle(
                                    color = if (active) IncomeEmerald else BluePrimary,
                                    radius = if (active) 5.5.dp.toPx() else 3.2.dp.toPx(),
                                    center = pt
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            weekPoints.forEachIndexed { idx, (day, _) ->
                                val active = idx == selectedDayIndex
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (active) BluePrimary else Color.Transparent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { selectedDayIndex = idx }
                                ) {
                                    Text(
                                        text = day.take(1),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) Color.White else ext.textSecondary,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            when (cols) {
                3 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Box(Modifier.weight(1f)) { incomeCard(Modifier) }
                            Box(Modifier.weight(1f)) { expenseCard(Modifier) }
                            Box(Modifier.weight(1f)) { savingsCard(Modifier) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Box(Modifier.weight(1.15f)) { spendingGraphCard(Modifier) }
                            Box(Modifier.weight(0.85f)) { budgetCard(Modifier) }
                        }
                    }
                }
                2 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Box(Modifier.weight(1f)) { incomeCard(Modifier) }
                            Box(Modifier.weight(1f)) { expenseCard(Modifier) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Box(Modifier.weight(1f)) { savingsCard(Modifier) }
                            Box(Modifier.weight(1f)) { budgetCard(Modifier) }
                        }
                        spendingGraphCard(Modifier)
                    }
                }
                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        incomeCard(Modifier)
                        expenseCard(Modifier)
                        savingsCard(Modifier)
                        spendingGraphCard(Modifier)
                        budgetCard(Modifier)
                    }
                }
            }
        }
    }
}

private data class ShowcaseFeatureItem(
    val id: Int,
    val title: String,
    val description: String,
    val detail: String,
    val icon: ImageVector,
    val accent: Color
)

private val ShowcaseFeatures = listOf(
    ShowcaseFeatureItem(
        id = 0,
        title = "Smart Expense Tracking",
        description = "Track every rupee with simple transaction management.",
        detail = "Log expenses and income with custom categories, payment methods, search filters, recurring schedules, and instant CSV export.",
        icon = Icons.Rounded.ReceiptLong,
        accent = BluePrimary
    ),
    ShowcaseFeatureItem(
        id = 1,
        title = "Interactive Statistics",
        description = "Understand your money through beautiful charts and graphs.",
        detail = "Explore bar charts, category donut charts, daily trends, and monthly financial reports computed 100% locally on your device.",
        icon = Icons.Rounded.PieChart,
        accent = IncomeEmerald
    ),
    ShowcaseFeatureItem(
        id = 2,
        title = "Budget Management",
        description = "Set limits and stay in control of your spending.",
        detail = "Assign monthly limits per category and see live remaining amounts with early threshold alerts before overspending happens.",
        icon = Icons.Rounded.AccountBalanceWallet,
        accent = BluePrimaryDark
    ),
    ShowcaseFeatureItem(
        id = 3,
        title = "Savings Goals",
        description = "Turn your financial goals into achievable milestones.",
        detail = "Track progress toward emergency funds, travel, or gadgets with dedicated milestone bars and quick goal contributions.",
        icon = Icons.Rounded.Savings,
        accent = IncomeEmerald
    ),
    ShowcaseFeatureItem(
        id = 4,
        title = "Privacy First",
        description = "Your financial records stay on your device.",
        detail = "Zero cloud databases, zero advertising SDKs, and zero financial telemetry. Protect access with PBKDF2 PIN and native biometric lock.",
        icon = Icons.Rounded.Shield,
        accent = BluePrimary
    ),
    ShowcaseFeatureItem(
        id = 5,
        title = "Secure Backup",
        description = "Keep your information protected with encrypted backups.",
        detail = "Automatic rolling Keystore-encrypted snapshots plus passphrase-protected AES-256-GCM .cwbackup files with preview-before-restore.",
        icon = Icons.Rounded.EnhancedEncryption,
        accent = IncomeEmerald
    ),
    ShowcaseFeatureItem(
        id = 6,
        title = "Offline Access",
        description = "Manage your finances even without an internet connection.",
        detail = "Every ledger entry, budget, chart, and encrypted snapshot works reliably on flights, subways, or anywhere without Wi-Fi or mobile data.",
        icon = Icons.Rounded.CloudOff,
        accent = BluePrimaryDark
    ),
    ShowcaseFeatureItem(
        id = 7,
        title = "Four Beautiful Themes",
        description = "Choose the appearance that feels right.",
        detail = "Switch effortlessly between Coinwise Blue, White Mode, Dark Mode, and Green Mode — plus an optional Neon glow accent.",
        icon = Icons.Rounded.Palette,
        accent = BluePrimary
    )
)

/**
 * Interactive 8-Card Feature Showcase: "Everything You Need. Nothing You Don't."
 */
@Composable
fun InteractiveFeatureShowcaseSection(
    reducedMotion: Boolean,
    currentThemeMode: CoinwiseThemeMode,
    onPreviewTheme: (CoinwiseThemeMode) -> Unit,
    onFeatureSelected: (WelcomeFeatureDetail) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    val pulsePhase = if (reducedMotion) 1f else {
        val transition = rememberInfiniteTransition(label = "featPulse")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "featWave"
        )
        p
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Everything You Need. Nothing You Don't.",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tap any feature card to explore how Coinwise protects and simplifies your finances.",
                style = MaterialTheme.typography.bodyMedium,
                color = ext.textSecondary
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cols = when {
                maxWidth >= 960.dp -> 4
                maxWidth >= 560.dp -> 2
                else -> 1
            }

            val rows = ShowcaseFeatures.chunked(cols)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            Box(modifier = Modifier.weight(1f)) {
                                FeatureShowcaseCard(
                                    item = item,
                                    pulsePhase = pulsePhase,
                                    reducedMotion = reducedMotion,
                                    currentThemeMode = currentThemeMode,
                                    onPreviewTheme = onPreviewTheme,
                                    onClick = {
                                        onFeatureSelected(
                                            WelcomeFeatureDetail(
                                                title = item.title,
                                                subtitle = item.description,
                                                detail = item.detail,
                                                icon = item.icon,
                                                accent = item.accent
                                            )
                                        )
                                    }
                                )
                            }
                        }
                        repeat(cols - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureShowcaseCard(
    item: ShowcaseFeatureItem,
    pulsePhase: Float,
    reducedMotion: Boolean,
    currentThemeMode: CoinwiseThemeMode,
    onPreviewTheme: (CoinwiseThemeMode) -> Unit,
    onClick: () -> Unit
) {
    val ext = LocalCoinwiseColors.current
    val interaction = remember { MutableInteractionSource() }
    val isHovered by interaction.collectIsHoveredAsState()
    val isPressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.97f
            isHovered -> 1.02f
            else -> 1f
        },
        animationSpec = spring(stiffness = 460f),
        label = "featCardScale"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 186.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isHovered) 12.dp else 4.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = item.accent.copy(alpha = 0.14f),
                spotColor = item.accent.copy(alpha = 0.18f)
            )
            .clip(RoundedCornerShape(22.dp))
            .hoverable(interaction)
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(),
                role = Role.Button,
                onClick = onClick
            )
            .testTag("feature_card_${item.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isHovered) item.accent.copy(alpha = 0.65f) else ext.glassBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Custom mini illustration per feature
            FeatureMiniIllustration(
                featureId = item.id,
                pulsePhase = pulsePhase,
                reducedMotion = reducedMotion,
                currentThemeMode = currentThemeMode,
                onPreviewTheme = onPreviewTheme
            )

            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = ext.textSecondary
            )
        }
    }
}

@Composable
private fun FeatureMiniIllustration(
    featureId: Int,
    pulsePhase: Float,
    reducedMotion: Boolean,
    currentThemeMode: CoinwiseThemeMode,
    onPreviewTheme: (CoinwiseThemeMode) -> Unit
) {
    val ext = LocalCoinwiseColors.current
    val wave = if (reducedMotion) 0.7f else 0.5f + 0.5f * sin(pulsePhase)

    when (featureId) {
        0 -> {
            // Smart Expense Tracking: Animated mini transaction rows
            Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ext.subtleSurface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Salary", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                        Text("+₹25k", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = IncomeEmerald, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ext.subtleSurface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Coffee", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                        Text("-₹220", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = ExpenseCoral, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        1 -> {
            // Interactive Statistics: Mini animated bar + donut chart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Canvas(modifier = Modifier.weight(1f).height(44.dp)) {
                    val heights = listOf(0.55f, 0.90f, 0.70f, 0.45f)
                    val slot = size.width / heights.size
                    heights.forEachIndexed { i, h ->
                        val bh = size.height * (h * (0.85f + 0.15f * wave))
                        drawRoundRect(
                            color = if (i == 1) IncomeEmerald else BluePrimary,
                            topLeft = Offset(i * slot + slot * 0.2f, size.height - bh),
                            size = Size(slot * 0.6f, bh),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }
                Canvas(modifier = Modifier.size(42.dp)) {
                    drawArc(
                        color = BluePrimary,
                        startAngle = -90f,
                        sweepAngle = 190f,
                        useCenter = false,
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = IncomeEmerald,
                        startAngle = 108f,
                        sweepAngle = 110f,
                        useCenter = false,
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ExpenseCoral,
                        startAngle = 226f,
                        sweepAngle = 36f,
                        useCenter = false,
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }
        2 -> {
            // Budget Management: Animated budget progress bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.height(52.dp)) {
                Spacer(Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Dining Cap", style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                    Text("${(58 + (wave * 10).toInt())}%", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = BluePrimary)
                }
                LinearProgressIndicator(
                    progress = { 0.58f + wave * 0.10f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = BluePrimary,
                    trackColor = BlueSecondary
                )
            }
        }
        3 -> {
            // Savings Goals: Growing milestone indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(shape = CircleShape, color = IncomeEmerald.copy(alpha = 0.14f), modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Savings, contentDescription = null, tint = IncomeEmerald)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Goal 75%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = IncomeEmerald)
                    LinearProgressIndicator(
                        progress = { 0.65f + wave * 0.15f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                        color = IncomeEmerald,
                        trackColor = BlueSecondary
                    )
                }
            }
        }
        4 -> {
            // Privacy First: Animated Shield & Lock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BluePrimary.copy(alpha = 0.10f + 0.08f * wave),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(24.dp))
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = IncomeEmerald.copy(alpha = 0.12f)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = IncomeEmerald, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("On-Device", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = IncomeEmerald)
                    }
                }
            }
        }
        5 -> {
            // Secure Backup: Encrypted .cwbackup badge + shield
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = IncomeEmerald.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, IncomeEmerald.copy(alpha = 0.35f))
                ) {
                    Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.EnhancedEncryption, contentDescription = null, tint = IncomeEmerald, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(".cwbackup", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = IncomeEmerald)
                    }
                }
                Text("AES-256", style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = ext.textSecondary)
            }
        }
        6 -> {
            // Offline Access: Offline badge + transaction pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BlueSecondary.copy(alpha = if (ext.isDark) 0.25f else 0.75f)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Offline Ready", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (ext.isDark) Color(0xFF93C5FD) else BluePrimaryDark)
                    }
                }
            }
        }
        else -> {
            // Four Beautiful Themes: Interactive miniature theme swatches
            val swatches = listOf(
                Triple(CoinwiseThemeMode.COINWISE_BLUE, BluePrimary, BlueSecondary),
                Triple(CoinwiseThemeMode.WHITE, WhitePrimary, WhiteBackground),
                Triple(CoinwiseThemeMode.DARK, DarkPrimary, DarkBackground),
                Triple(CoinwiseThemeMode.GREEN, GreenPrimary, GreenBackground)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                swatches.forEach { (mode, accent, bg) ->
                    val selected = currentThemeMode == mode
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = bg,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) accent else Color.Gray.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onPreviewTheme(mode) }
                            .semantics { contentDescription = "Preview ${mode.displayName} theme" }
                            .testTag("welcome_theme_swatch_${mode.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(accent),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun WelcomeFeatureDetailDialog(
    feature: WelcomeFeatureDetail,
    onDismiss: () -> Unit,
    onGetStarted: () -> Unit
) {
    val ext = LocalCoinwiseColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(shape = CircleShape, color = feature.accent.copy(alpha = 0.14f), modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(feature.icon, contentDescription = null, tint = feature.accent)
                }
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(feature.title, fontWeight = FontWeight.Bold)
                Text(feature.subtitle, style = MaterialTheme.typography.labelMedium, color = feature.accent)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(feature.detail, style = MaterialTheme.typography.bodyMedium, color = ext.textSecondary)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onGetStarted()
                },
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary, contentColor = Color.White)
            ) {
                Text("Get Started")
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors()
            ) {
                Text("Close")
            }
        }
    )
}
