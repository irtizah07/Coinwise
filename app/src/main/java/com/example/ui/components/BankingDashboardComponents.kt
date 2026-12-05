package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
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
import androidx.compose.ui.unit.sp
import com.example.domain.CurrencyFormatter
import com.example.domain.MonthlyReport
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.LocalCoinwiseMetrics
import com.example.ui.theme.MonoFontFamily

// Official CoinWise Banking Palette
val BankingBackground = Color(0xFFF4F7F5)
val BankingCardWhite = Color(0xFFFFFFFF)
val BankingPrimaryGreen = Color(0xFF064E3B)
val BankingSecondaryGreen = Color(0xFF14532D)
val BankingAccentGreen = Color(0xFF16A34A)
val BankingBorderColor = Color(0xFFDCE5DF)
private val BankingMetallicGold = Color(0xFFE2C87A)
private val BankingMetallicSilver = Color(0xFFD1FAE5)

/**
 * Premium Virtual Bank Card for CoinWise's offline personal finance vault.
 * Features a deep forest-green gradient (#064E3B -> #14532D), subtle architectural
 * bank columns/pediment artwork, embossed emblem, metallic debit-style chip,
 * animated card sheen, INR/currency indicator, masked local reference, and balance toggle.
 */
@Composable
fun PremiumBankingCard(
    totalBalanceMinor: Long,
    currencyCode: String,
    isBalanceVisible: Boolean,
    onToggleBalanceVisibility: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val currencyConfig = remember(currencyCode) { CurrencyFormatter.configFor(currencyCode) }

    val shineProgress = if (reducedMotion) 0.25f else {
        val transition = rememberInfiniteTransition(label = "bankCardShine")
        val p by transition.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shineOffset"
        )
        p
    }

    val shape = RoundedCornerShape(28.dp)
    val metrics = LocalCoinwiseMetrics.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = BankingPrimaryGreen.copy(alpha = 0.35f),
                spotColor = BankingSecondaryGreen.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        BankingPrimaryGreen,
                        Color(0xFF0A563B),
                        BankingSecondaryGreen
                    ),
                    start = Offset.Zero,
                    end = Offset(1100f, 750f)
                )
            )
            .drawBehind {
                val w = size.width
                val h = size.height

                // Subtle geometric security guilloche arcs
                drawCircle(
                    color = BankingMetallicSilver.copy(alpha = 0.06f),
                    radius = h * 0.95f,
                    center = Offset(w * 0.92f, h * 0.10f),
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = BankingMetallicGold.copy(alpha = 0.06f),
                    radius = h * 0.72f,
                    center = Offset(w * 0.92f, h * 0.10f),
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.04f),
                    radius = h * 0.55f,
                    center = Offset(w * 0.10f, h * 0.95f)
                )

                // Minimal Bank Building Architectural Silhouette (right/bottom subtle watermark)
                val archAlpha = 0.08f
                val archStroke = Color.White.copy(alpha = archAlpha)
                val archLeft = w * 0.56f
                val archWidth = w * 0.38f
                val archRight = archLeft + archWidth
                val roofTopY = h * 0.24f
                val corniceY = h * 0.39f
                val plinthY = h * 0.80f

                // Pediment triangle
                val pediment = Path().apply {
                    moveTo(archLeft - 4.dp.toPx(), corniceY)
                    lineTo(archLeft + archWidth / 2f, roofTopY)
                    lineTo(archRight + 4.dp.toPx(), corniceY)
                    close()
                }
                drawPath(path = pediment, color = archStroke, style = Stroke(width = 1.4.dp.toPx()))
                // Cornice beam
                drawLine(
                    color = archStroke,
                    start = Offset(archLeft - 6.dp.toPx(), corniceY + 4.dp.toPx()),
                    end = Offset(archRight + 6.dp.toPx(), corniceY + 4.dp.toPx()),
                    strokeWidth = 2.dp.toPx()
                )
                // 4 Classic Architectural Columns
                val colCount = 4
                val colSpacing = archWidth / (colCount + 1)
                for (i in 1..colCount) {
                    val cx = archLeft + colSpacing * i
                    drawLine(
                        color = archStroke,
                        start = Offset(cx, corniceY + 8.dp.toPx()),
                        end = Offset(cx, plinthY),
                        strokeWidth = 5.dp.toPx(),
                        cap = StrokeCap.Butt
                    )
                }
                // Plinth steps
                drawLine(
                    color = archStroke,
                    start = Offset(archLeft - 8.dp.toPx(), plinthY + 3.dp.toPx()),
                    end = Offset(archRight + 8.dp.toPx(), plinthY + 3.dp.toPx()),
                    strokeWidth = 2.dp.toPx()
                )
                drawLine(
                    color = archStroke,
                    start = Offset(archLeft - 14.dp.toPx(), plinthY + 9.dp.toPx()),
                    end = Offset(archRight + 14.dp.toPx(), plinthY + 9.dp.toPx()),
                    strokeWidth = 2.dp.toPx()
                )

                // Abstract ascending financial line
                val trendPath = Path().apply {
                    moveTo(w * 0.04f, h * 0.86f)
                    cubicTo(w * 0.28f, h * 0.72f, w * 0.45f, h * 0.80f, w * 0.78f, h * 0.46f)
                }
                drawPath(
                    path = trendPath,
                    color = BankingMetallicGold.copy(alpha = 0.14f),
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                )

                // Subtle animated diagonal metallic card shine
                val shineX = w * shineProgress
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.09f),
                            BankingMetallicGold.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        start = Offset(shineX - w * 0.22f, 0f),
                        end = Offset(shineX + w * 0.22f, h)
                    ),
                    size = size
                )
            }
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        BankingMetallicGold.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.22f),
                        BankingMetallicSilver.copy(alpha = 0.35f)
                    )
                ),
                shape = shape
            )
    ) {
        val isCompactCard = maxWidth < 340.dp
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isCompactCard) 16.dp else metrics.cardPadding),
            verticalArrangement = Arrangement.spacedBy(if (isCompactCard) 12.dp else 16.dp)
        ) {
            // Card Top Row: Embossed Bank Emblem + Brand + Currency Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isCompactCard) 8.dp else 10.dp)
                ) {
                    // Embossed-style Banking Emblem
                    Box(
                        modifier = Modifier
                            .size(if (isCompactCard) 34.dp else 40.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.22f),
                                        Color.White.copy(alpha = 0.06f)
                                    )
                                )
                            )
                            .border(1.dp, BankingMetallicGold.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = "Coinwise Personal Vault Emblem",
                            tint = BankingMetallicGold,
                            modifier = Modifier.size(if (isCompactCard) 17.dp else 20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "COINWISE",
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "PERSONAL VAULT",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 0.9.sp,
                            color = BankingMetallicSilver.copy(alpha = 0.80f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Small Currency Indicator Pill (e.g. INR • ₹)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, BankingMetallicGold.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "${currencyConfig.code} • ${currencyConfig.symbol}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Card Middle Row: Debit-Inspired Metallic EMV Chip + Total Balance + Show/Hide Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Total Balance",
                            style = MaterialTheme.typography.labelLarge,
                            color = BankingMetallicSilver.copy(alpha = 0.88f)
                        )
                        Spacer(Modifier.width(6.dp))
                        IconButton(
                            onClick = onToggleBalanceVisibility,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("toggle_balance_visibility")
                        ) {
                            Icon(
                                imageVector = if (isBalanceVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = if (isBalanceVisible) "Hide balance" else "Show balance",
                                tint = Color.White.copy(alpha = 0.90f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    AnimatedContent(
                        targetState = isBalanceVisible,
                        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                        label = "balanceReveal"
                    ) { visible ->
                        Text(
                            text = if (visible) {
                                CurrencyFormatter.formatMinor(totalBalanceMinor, currencyCode)
                            } else {
                                "${currencyConfig.symbol} ••••••"
                            },
                            style = if (isCompactCard) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("hero_total_balance")
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                // Subtle Metallic Debit-Inspired Chip
                CardMetallicChip(
                    modifier = Modifier.size(
                        width = if (isCompactCard) 38.dp else 46.dp,
                        height = if (isCompactCard) 28.dp else 34.dp
                    )
                )
            }

            // Card Bottom Row: Masked Reference Number + Offline Local Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "VAULT REFERENCE",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.8.sp,
                        color = BankingMetallicSilver.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "••••  ••••  ••••  8420",
                        style = if (isCompactCard) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                        fontFamily = MonoFontFamily,
                        letterSpacing = if (isCompactCard) 0.6.sp else 1.2.sp,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = BankingAccentGreen.copy(alpha = 0.28f),
                    border = BorderStroke(0.8.dp, Color(0xFF4ADE80).copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "OFFLINE VAULT",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = Color(0xFFDCFCE7),
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CardMetallicChip(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cr = 7.dp.toPx()
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFF3E2A9),
                    Color(0xFFD4AF37),
                    Color(0xFFFCEFB4),
                    Color(0xFFB8922E)
                ),
                start = Offset.Zero,
                end = Offset(w, h)
            ),
            cornerRadius = CornerRadius(cr, cr)
        )
        drawRoundRect(
            color = Color(0xFF785C12).copy(alpha = 0.45f),
            cornerRadius = CornerRadius(cr, cr),
            style = Stroke(width = 1.dp.toPx())
        )
        val lineColor = Color(0xFF6B4F0E).copy(alpha = 0.45f)
        val sw = 1.dp.toPx()
        drawLine(lineColor, Offset(w * 0.34f, 0f), Offset(w * 0.34f, h), strokeWidth = sw)
        drawLine(lineColor, Offset(w * 0.66f, 0f), Offset(w * 0.66f, h), strokeWidth = sw)
        drawLine(lineColor, Offset(0f, h * 0.36f), Offset(w * 0.34f, h * 0.36f), strokeWidth = sw)
        drawLine(lineColor, Offset(0f, h * 0.66f), Offset(w * 0.34f, h * 0.66f), strokeWidth = sw)
        drawLine(lineColor, Offset(w * 0.66f, h * 0.36f), Offset(w, h * 0.36f), strokeWidth = sw)
        drawLine(lineColor, Offset(w * 0.66f, h * 0.66f), Offset(w, h * 0.66f), strokeWidth = sw)
    }
}

/**
 * Organized Total Income, Total Expenses, and Available Savings banking summary cards.
 */
@Composable
fun BankingMetricsSummaryRow(
    incomeMinor: Long,
    expenseMinor: Long,
    savingsMinor: Long,
    currencyCode: String,
    isBalanceVisible: Boolean,
    cardSurface: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    val sym = remember(currencyCode) { CurrencyFormatter.configFor(currencyCode).symbol }

    val incomeStr = if (isBalanceVisible) CurrencyFormatter.formatMinorCompact(incomeMinor, currencyCode) else "$sym ••••"
    val expenseStr = if (isBalanceVisible) CurrencyFormatter.formatMinorCompact(expenseMinor, currencyCode) else "$sym ••••"
    val savingsStr = if (isBalanceVisible) CurrencyFormatter.formatMinorCompact(savingsMinor, currencyCode) else "$sym ••••"

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val compactStack = maxWidth < 340.dp
        if (compactStack) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BankingMetricTile(
                    label = "Total Income",
                    value = incomeStr,
                    icon = Icons.Rounded.ArrowDownward,
                    accent = BankingAccentGreen,
                    cardSurface = cardSurface,
                    borderColor = borderColor
                )
                BankingMetricTile(
                    label = "Total Expenses",
                    value = expenseStr,
                    icon = Icons.Rounded.ArrowUpward,
                    accent = ExpenseCoral,
                    cardSurface = cardSurface,
                    borderColor = borderColor
                )
                BankingMetricTile(
                    label = "Available Savings",
                    value = savingsStr,
                    icon = Icons.Rounded.Savings,
                    accent = if (ext.isDark) Color(0xFF4ADE80) else BankingPrimaryGreen,
                    cardSurface = cardSurface,
                    borderColor = borderColor
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BankingMetricTile(
                    label = "Total Income",
                    value = incomeStr,
                    icon = Icons.Rounded.ArrowDownward,
                    accent = BankingAccentGreen,
                    cardSurface = cardSurface,
                    borderColor = borderColor,
                    modifier = Modifier.weight(1f)
                )
                BankingMetricTile(
                    label = "Total Expenses",
                    value = expenseStr,
                    icon = Icons.Rounded.ArrowUpward,
                    accent = ExpenseCoral,
                    cardSurface = cardSurface,
                    borderColor = borderColor,
                    modifier = Modifier.weight(1f)
                )
                BankingMetricTile(
                    label = "Available Savings",
                    value = savingsStr,
                    icon = Icons.Rounded.Savings,
                    accent = if (ext.isDark) Color(0xFF4ADE80) else BankingPrimaryGreen,
                    cardSurface = cardSurface,
                    borderColor = borderColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BankingMetricTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    cardSurface: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardSurface,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.14f),
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Refined Banking Quick Action tile with hover, press spring, and 48dp+ touch target.
 */
@Composable
fun BankingQuickActionTile(
    label: String,
    icon: ImageVector,
    accent: Color,
    cardSurface: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.96f
            hovered -> 1.02f
            else -> 1f
        },
        animationSpec = spring(stiffness = 520f),
        label = "quickActionScale"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardSurface,
        border = BorderStroke(1.dp, if (hovered) accent.copy(alpha = 0.6f) else borderColor),
        shadowElevation = if (hovered) 6.dp else 2.dp,
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .hoverable(interaction)
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(),
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = label }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.13f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Monthly Financial Summary card using crisp banking surface styling.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonthlyFinancialSummaryCard(
    report: MonthlyReport?,
    currencyCode: String,
    isBalanceVisible: Boolean,
    cardSurface: Color,
    borderColor: Color,
    onViewDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    val metrics = LocalCoinwiseMetrics.current
    val sym = remember(currencyCode) { CurrencyFormatter.configFor(currencyCode).symbol }

    val monthLabel = report?.monthLabel ?: "This Month"
    val mIncome = report?.totalIncomeMinor ?: 0L
    val mExpense = report?.totalExpenseMinor ?: 0L
    val mNet = report?.netSavingsMinor ?: 0L
    val txCount = report?.transactionCount ?: 0
    val savingsRate = if (mIncome > 0L) {
        ((mNet.toFloat() / mIncome.toFloat()) * 100f).coerceIn(0f, 100f)
    } else 0f

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardSurface,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onViewDetails)
            .testTag("monthly_financial_summary_card")
    ) {
        Column(
            modifier = Modifier.padding(metrics.cardPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Monthly Financial Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$monthLabel • $txCount local records",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = BankingAccentGreen.copy(alpha = 0.12f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = BankingAccentGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val stackNarrow = maxWidth < 300.dp
                if (stackNarrow) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MonthlyCashMetricItem(
                            label = "Monthly Inflow",
                            value = if (isBalanceVisible) CurrencyFormatter.formatMinorCompact(mIncome, currencyCode) else "$sym ••••",
                            color = BankingAccentGreen
                        )
                        MonthlyCashMetricItem(
                            label = "Monthly Outflow",
                            value = if (isBalanceVisible) CurrencyFormatter.formatMinorCompact(mExpense, currencyCode) else "$sym ••••",
                            color = ExpenseCoral
                        )
                        MonthlyCashMetricItem(
                            label = "Net Cash Flow",
                            value = if (isBalanceVisible) CurrencyFormatter.formatMinorCompact(mNet, currencyCode) else "$sym ••••",
                            color = if (mNet >= 0L) BankingAccentGreen else ExpenseCoral
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MonthlyCashMetricItem(
                            label = "Monthly Inflow",
                            value = if (isBalanceVisible) CurrencyFormatter.formatMinorCompact(mIncome, currencyCode) else "$sym ••••",
                            color = BankingAccentGreen,
                            modifier = Modifier.weight(1f)
                        )
                        MonthlyCashMetricItem(
                            label = "Monthly Outflow",
                            value = if (isBalanceVisible) CurrencyFormatter.formatMinorCompact(mExpense, currencyCode) else "$sym ••••",
                            color = ExpenseCoral,
                            modifier = Modifier.weight(1f)
                        )
                        MonthlyCashMetricItem(
                            label = "Net Cash Flow",
                            value = if (isBalanceVisible) CurrencyFormatter.formatMinorCompact(mNet, currencyCode) else "$sym ••••",
                            color = if (mNet >= 0L) BankingAccentGreen else ExpenseCoral,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Monthly Savings Ratio",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.textSecondary
                    )
                    Text(
                        text = "${savingsRate.toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = BankingAccentGreen
                    )
                }
                LinearProgressIndicator(
                    progress = { (savingsRate / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape),
                    color = BankingAccentGreen,
                    trackColor = borderColor.copy(alpha = 0.65f)
                )
            }
        }
    }
}

@Composable
private fun MonthlyCashMetricItem(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ext.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
