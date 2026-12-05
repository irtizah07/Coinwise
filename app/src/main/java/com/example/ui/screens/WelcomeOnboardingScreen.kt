package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.CurrencyFormatter
import com.example.ui.components.FinancialGrowthCalculatorSection
import com.example.ui.components.FloatingFinancialWidgetsSection
import com.example.ui.components.InteractiveFeatureShowcaseSection
import com.example.ui.components.InteractiveStatsPreviewSection
import com.example.ui.components.OnboardingSlideIllustration
import com.example.ui.components.WelcomeAmbientBackground
import com.example.ui.components.WelcomeFeatureDetail
import com.example.ui.components.WelcomeFeatureDetailDialog
import com.example.ui.components.WelcomeHeroIllustration
import com.example.ui.components.rememberReducedMotion
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BluePrimaryDark
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.CoinwiseThemeMode
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.LocalCoinwiseMetrics
import com.example.ui.theme.NeonCyanHighlight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private data class OnboardingSlideData(
    val title: String,
    val description: String
)

private val OnboardingSlides = listOf(
    OnboardingSlideData(
        title = "Know Your Money.",
        description = "Track income and expenses without unnecessary complexity."
    ),
    OnboardingSlideData(
        title = "Understand Your Habits.",
        description = "Discover spending patterns through interactive statistics."
    ),
    OnboardingSlideData(
        title = "Build Your Future.",
        description = "Set savings goals and make progress one step at a time."
    )
)

private enum class WelcomeOverlay {
    NONE, PRIVACY_POLICY, LICENSES
}

@Composable
fun WelcomeOnboardingScreen(
    selectedCurrencyCode: String,
    currentThemeMode: CoinwiseThemeMode,
    isPinAlreadySet: Boolean,
    onSelectCurrency: (String) -> Unit,
    onSelectTheme: (CoinwiseThemeMode) -> Unit,
    onSetDisplayName: (String) -> Unit,
    onSetupPin: (String) -> Unit,
    onOptionalGoogleSignIn: () -> Unit,
    onCompleteOnboarding: () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var showSetupSheet by remember { mutableStateOf(false) }
    var activeFeatureDetail by remember { mutableStateOf<WelcomeFeatureDetail?>(null) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var activeOverlay by remember { mutableStateOf(WelcomeOverlay.NONE) }

    when (activeOverlay) {
        WelcomeOverlay.PRIVACY_POLICY -> {
            PrivacyPolicyScreen(onBack = { activeOverlay = WelcomeOverlay.NONE })
            return
        }
        WelcomeOverlay.LICENSES -> {
            OpenSourceLicensesScreen(onBack = { activeOverlay = WelcomeOverlay.NONE })
            return
        }
        WelcomeOverlay.NONE -> Unit
    }

    WelcomeAmbientBackground(reducedMotion = reducedMotion) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            val horizontalPad = when {
                maxWidth >= 1200.dp -> 48.dp
                maxWidth >= 700.dp -> 28.dp
                maxWidth < 360.dp -> 14.dp
                else -> 18.dp
            }

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .widthIn(max = 1180.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = horizontalPad,
                        end = horizontalPad,
                        top = 12.dp,
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(32.dp)
                ) {
                    // 1. Coinwise Logo and Navigation
                    item(key = "nav_bar") {
                        WelcomeTopNavigationBar(
                            onNavigateSection = { index ->
                                scope.launch { listState.animateScrollToItem(index) }
                            },
                            onGetStarted = { showSetupSheet = true }
                        )
                    }

                    // 2. Hero Section + 3. Animated Financial Growth Illustration
                    item(key = "hero_section") {
                        ResponsiveHeroSection(
                            reducedMotion = reducedMotion,
                            onGetStarted = { showSetupSheet = true },
                            onExploreCoinwise = {
                                scope.launch { listState.animateScrollToItem(6) }
                            }
                        )
                    }

                    // 4. Floating Financial Widgets (5 DEMO Cards)
                    item(key = "floating_widgets") {
                        FloatingFinancialWidgetsSection(
                            reducedMotion = reducedMotion,
                            onWidgetSelected = { detail -> activeFeatureDetail = detail }
                        )
                    }

                    // 5. Interactive Feature Showcase ("Everything You Need. Nothing You Don't.")
                    item(key = "feature_showcase") {
                        InteractiveFeatureShowcaseSection(
                            reducedMotion = reducedMotion,
                            currentThemeMode = currentThemeMode,
                            onPreviewTheme = onSelectTheme,
                            onFeatureSelected = { detail -> activeFeatureDetail = detail }
                        )
                    }

                    // 6. Interactive Statistics Preview ("Your Money, Made Visual.")
                    item(key = "stats_preview") {
                        InteractiveStatsPreviewSection(reducedMotion = reducedMotion)
                    }

                    // 7. Financial Growth Calculator ("Small Savings. Big Possibilities.")
                    item(key = "savings_calculator") {
                        FinancialGrowthCalculatorSection(reducedMotion = reducedMotion)
                    }

                    // 8. Three-Slide Interactive Onboarding Preview
                    item(key = "onboarding_preview") {
                        InlineOnboardingTourSection(
                            reducedMotion = reducedMotion,
                            onSkip = { showSetupSheet = true },
                            onGetStarted = { showSetupSheet = true }
                        )
                    }

                    // 9. Privacy and Offline-First Section
                    item(key = "privacy_section") {
                        PrivacyOfflineFirstSection()
                    }

                    // 10. Final Get Started Section
                    item(key = "final_cta") {
                        FinalGetStartedSection(
                            onGetStarted = { showSetupSheet = true },
                            onScrollToTop = {
                                scope.launch { listState.animateScrollToItem(0) }
                            }
                        )
                    }

                    // 11. Footer (Privacy Policy, Open Source Licenses, About Coinwise)
                    item(key = "footer") {
                        WelcomeFooterSection(
                            onOpenPrivacyPolicy = { activeOverlay = WelcomeOverlay.PRIVACY_POLICY },
                            onOpenLicenses = { activeOverlay = WelcomeOverlay.LICENSES },
                            onOpenAbout = { showAboutDialog = true }
                        )
                    }
                }
            }
        }
    }

    if (activeFeatureDetail != null) {
        WelcomeFeatureDetailDialog(
            feature = activeFeatureDetail!!,
            onDismiss = { activeFeatureDetail = null },
            onGetStarted = { showSetupSheet = true }
        )
    }

    if (showAboutDialog) {
        AboutCoinwiseDialog(onDismiss = { showAboutDialog = false })
    }

    if (showSetupSheet) {
        QuickSetupSheet(
            selectedCurrencyCode = selectedCurrencyCode,
            isPinAlreadySet = isPinAlreadySet,
            onDismiss = { showSetupSheet = false },
            onSelectCurrency = onSelectCurrency,
            onSetDisplayName = onSetDisplayName,
            onSetupPin = onSetupPin,
            onOptionalGoogleSignIn = onOptionalGoogleSignIn,
            onFinish = {
                showSetupSheet = false
                onCompleteOnboarding()
            }
        )
    }
}

@Composable
private fun WelcomeTopNavigationBar(
    onNavigateSection: (Int) -> Unit,
    onGetStarted: () -> Unit
) {
    val ext = LocalCoinwiseColors.current
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val showDesktopNav = maxWidth >= 820.dp
        val isVeryNarrow = maxWidth < 360.dp

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(42.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_coinwise_logo),
                        contentDescription = "Coinwise Logo",
                        modifier = Modifier.padding(5.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "COINWISE",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    if (!isVeryNarrow) {
                        Text(
                            text = "Take Control. Spend Wisely.",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.textSecondary
                        )
                    }
                }
            }

            if (showDesktopNav) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(onClick = { onNavigateSection(3) }) { Text("Features") }
                    TextButton(onClick = { onNavigateSection(4) }) { Text("Stats") }
                    TextButton(onClick = { onNavigateSection(5) }) { Text("Calculator") }
                    TextButton(onClick = { onNavigateSection(6) }) { Text("Tour") }
                    TextButton(onClick = { onNavigateSection(7) }) { Text("Privacy") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onGetStarted,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary, contentColor = Color.White),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Get Started", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (!isVeryNarrow) {
                        TextButton(
                            onClick = { onNavigateSection(6) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Tour")
                        }
                    }
                    Button(
                        onClick = onGetStarted,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Start", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResponsiveHeroSection(
    reducedMotion: Boolean,
    onGetStarted: () -> Unit,
    onExploreCoinwise: () -> Unit
) {
    val ext = LocalCoinwiseColors.current
    var showLine1 by remember { mutableStateOf(reducedMotion) }
    var showLine2 by remember { mutableStateOf(reducedMotion) }
    var showBody by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) {
            delay(80)
            showLine1 = true
            delay(180)
            showLine2 = true
            delay(160)
            showBody = true
        }
    }

    val highlightFloatY = if (reducedMotion) 0f else {
        val transition = rememberInfiniteTransition(label = "textFloat")
        val offset by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(3400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "textFloatWave"
        )
        sin(offset) * 3.5f
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWideDesktop = maxWidth >= 840.dp
        val isSmallPhone = maxWidth < 360.dp
        val sideBySideCta = maxWidth >= 480.dp

        if (isWideDesktop) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1.05f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AnimatedHeadlineBlock(
                        showLine1 = showLine1,
                        showLine2 = showLine2,
                        showBody = showBody,
                        highlightFloatY = highlightFloatY,
                        centered = false,
                        compactFont = false
                    )
                    HeroCtaButtons(
                        onGetStarted = onGetStarted,
                        onExploreCoinwise = onExploreCoinwise,
                        sideBySide = true,
                        modifier = Modifier.widthIn(max = 460.dp)
                    )
                    Text(
                        text = "Your money. Your device. Your control.",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.textSecondary
                    )
                }

                WelcomeHeroIllustration(
                    reducedMotion = reducedMotion,
                    modifier = Modifier
                        .weight(0.95f)
                        .height(360.dp)
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                WelcomeHeroIllustration(
                    reducedMotion = reducedMotion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isSmallPhone) 235.dp else 275.dp)
                )

                AnimatedHeadlineBlock(
                    showLine1 = showLine1,
                    showLine2 = showLine2,
                    showBody = showBody,
                    highlightFloatY = highlightFloatY,
                    centered = true,
                    compactFont = isSmallPhone
                )

                HeroCtaButtons(
                    onGetStarted = onGetStarted,
                    onExploreCoinwise = onExploreCoinwise,
                    sideBySide = sideBySideCta,
                    modifier = Modifier.widthIn(max = 460.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Your money. Your device. Your control.",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnimatedHeadlineBlock(
    showLine1: Boolean,
    showLine2: Boolean,
    showBody: Boolean,
    highlightFloatY: Float,
    centered: Boolean,
    compactFont: Boolean
) {
    val ext = LocalCoinwiseColors.current
    val align = if (centered) Alignment.CenterHorizontally else Alignment.Start
    val textAlign = if (centered) TextAlign.Center else TextAlign.Start
    val titleSize = if (compactFont) 24.sp else 34.sp
    val titleLineHeight = if (compactFont) 30.sp else 42.sp

    val tomorrowGradient = Brush.linearGradient(
        colors = listOf(BluePrimary, BluePrimaryDark, NeonCyanHighlight)
    )

    Column(horizontalAlignment = align) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = BlueSecondary.copy(alpha = if (ext.isDark) 0.22f else 0.72f)
        ) {
            Text(
                text = "Your financial future starts with the little things you do today.",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (ext.isDark) Color(0xFF93C5FD) else BluePrimaryDark,
                textAlign = textAlign,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        AnimatedVisibility(
            visible = showLine1,
            enter = fadeIn(tween(420)) + slideInVertically(tween(420, easing = FastOutSlowInEasing)) { it / 2 }
        ) {
            Text(
                text = "Save Today.",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = titleSize,
                    lineHeight = titleLineHeight
                ),
                fontWeight = FontWeight.Bold,
                textAlign = textAlign
            )
        }

        AnimatedVisibility(
            visible = showLine2,
            enter = fadeIn(tween(480)) + slideInVertically(tween(480, easing = FastOutSlowInEasing)) { it / 2 }
        ) {
            FlowRow(
                horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Build ",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = titleSize,
                        lineHeight = titleLineHeight
                    ),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(brush = tomorrowGradient)) {
                            append("Your Tomorrow.")
                        }
                    },
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = titleSize,
                        lineHeight = titleLineHeight
                    ),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset { IntOffset(0, highlightFloatY.roundToInt()) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        AnimatedVisibility(
            visible = showBody,
            enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 3 }
        ) {
            Text(
                text = "Take control of your money, understand your spending and turn small savings into a better financial future.",
                style = MaterialTheme.typography.bodyMedium,
                color = ext.textSecondary,
                textAlign = textAlign
            )
        }
    }
}

@Composable
private fun HeroCtaButtons(
    onGetStarted: () -> Unit,
    onExploreCoinwise: () -> Unit,
    sideBySide: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    val primaryInteraction = remember { MutableInteractionSource() }
    val primaryHovered by primaryInteraction.collectIsHoveredAsState()
    val primaryPressed by primaryInteraction.collectIsPressedAsState()
    val primaryScale by animateFloatAsState(
        targetValue = when {
            primaryPressed -> 0.97f
            primaryHovered -> 1.02f
            else -> 1f
        },
        animationSpec = spring(stiffness = 560f),
        label = "primaryScale"
    )

    val primaryButton: @Composable (Modifier) -> Unit = { m ->
        Button(
            onClick = onGetStarted,
            interactionSource = primaryInteraction,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BluePrimary,
                contentColor = Color.White
            ),
            modifier = m
                .heightIn(min = 52.dp)
                .hoverable(primaryInteraction)
                .graphicsLayer {
                    scaleX = primaryScale
                    scaleY = primaryScale
                }
                .shadow(
                    elevation = if (primaryHovered) 14.dp else 9.dp,
                    shape = RoundedCornerShape(18.dp),
                    ambientColor = BluePrimary.copy(alpha = 0.45f),
                    spotColor = BluePrimary.copy(alpha = 0.55f)
                )
                .testTag("welcome_get_started_button")
        ) {
            Text("Get Started", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }

    val exploreButton: @Composable (Modifier) -> Unit = { m ->
        OutlinedButton(
            onClick = onExploreCoinwise,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, ext.glassBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = ext.glassSurface.copy(alpha = 0.78f),
                contentColor = MaterialTheme.colorScheme.onBackground
            ),
            modifier = m
                .heightIn(min = 52.dp)
                .testTag("welcome_explore_button")
        ) {
            Text("Explore Coinwise", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }

    if (sideBySide) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            primaryButton(Modifier.weight(1f))
            exploreButton(Modifier.weight(1f))
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            primaryButton(Modifier.fillMaxWidth())
            exploreButton(Modifier.fillMaxWidth())
        }
    }
}

/**
 * Interactive 3-Slide Onboarding Preview directly embedded on the Welcome Page.
 */
@Composable
private fun InlineOnboardingTourSection(
    reducedMotion: Boolean,
    onSkip: () -> Unit,
    onGetStarted: () -> Unit
) {
    val ext = LocalCoinwiseColors.current
    val pagerState = rememberPagerState(pageCount = { OnboardingSlides.size })
    val scope = rememberCoroutineScope()

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.glassBorder),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Walkthrough",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tour_skip_button")
                ) {
                    Text("Skip")
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val slide = OnboardingSlides[page]
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val wideSlide = maxWidth >= 660.dp
                    if (wideSlide) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            OnboardingSlideIllustration(
                                slideIndex = page,
                                reducedMotion = reducedMotion,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(190.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "STEP ${page + 1} OF ${OnboardingSlides.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BluePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = slide.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = slide.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.textSecondary
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OnboardingSlideIllustration(
                                slideIndex = page,
                                reducedMotion = reducedMotion,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                            )
                            Text(
                                text = slide.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = slide.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.widthIn(max = 420.dp)
                            )
                        }
                    }
                }
            }

            // Animated Page Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(OnboardingSlides.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (isSelected) 28.dp else 9.dp,
                        animationSpec = spring(stiffness = 450f),
                        label = "dotW"
                    )
                    Box(
                        modifier = Modifier
                            .height(9.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(if (isSelected) BluePrimary else BlueSecondary)
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(index) }
                            }
                    )
                }
            }

            // Previous & Next / Get Started buttons
            val isFirst = pagerState.currentPage == 0
            val isLast = pagerState.currentPage == OnboardingSlides.lastIndex
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (!isFirst) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        }
                    },
                    enabled = !isFirst,
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("tour_prev_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Previous", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                Button(
                    onClick = {
                        if (isLast) onGetStarted()
                        else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1.25f)
                        .heightIn(min = 50.dp)
                        .testTag(if (isLast) "tour_get_started_button" else "tour_next_button")
                ) {
                    Text(
                        if (isLast) "Get Started" else "Next",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

/**
 * 9. Privacy and Offline-First Section.
 */
@Composable
private fun PrivacyOfflineFirstSection() {
    val ext = LocalCoinwiseColors.current
    val pillars = listOf(
        Triple(Icons.Rounded.CloudOff, "100% Offline First", "Works anywhere without Wi-Fi or mobile data."),
        Triple(Icons.Rounded.Lock, "PIN & Biometric Vault", "PBKDF2-salted PIN lock plus native fingerprint/face unlock."),
        Triple(Icons.Rounded.EnhancedEncryption, "AES-256 Encrypted Backups", "Private snapshots and passphrase-protected export files.")
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = BlueSecondary.copy(alpha = if (ext.isDark) 0.16f else 0.45f),
        border = BorderStroke(1.dp, ext.glassBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = BluePrimary)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Built Around Your Privacy",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Your money deserves a plan. Your future deserves a start. Coinwise keeps every transaction, budget, and savings goal exclusively on your device — never uploaded or sold.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 700.dp
                if (isWide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        pillars.forEach { (icon, title, desc) ->
                            PrivacyPillarCard(icon, title, desc, Modifier.weight(1f))
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        pillars.forEach { (icon, title, desc) ->
                            PrivacyPillarCard(icon, title, desc, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyPillarCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.glassBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = CircleShape, color = IncomeEmerald.copy(alpha = 0.14f), modifier = Modifier.size(38.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = IncomeEmerald, modifier = Modifier.size(20.dp))
                }
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
            }
        }
    }
}

/**
 * 10. Final Get Started Section.
 */
@Composable
private fun FinalGetStartedSection(
    onGetStarted: () -> Unit,
    onScrollToTop: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.Transparent,
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(colors = listOf(BluePrimary, BluePrimaryDark))
                )
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Save Today. Build Your Tomorrow.",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Set up your private offline ledger in less than 30 seconds.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onGetStarted,
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = BluePrimaryDark),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("final_get_started_button")
                    ) {
                        Text("Get Started", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    OutlinedButton(
                        onClick = onScrollToTop,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier.heightIn(min = 52.dp)
                    ) {
                        Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Back to Top")
                    }
                }
            }
        }
    }
}

/**
 * 11. Footer with Privacy Policy, Open Source Licenses and About Coinwise.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeFooterSection(
    onOpenPrivacyPolicy: () -> Unit,
    onOpenLicenses: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val ext = LocalCoinwiseColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalDivider(color = ext.glassBorder)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            TextButton(
                onClick = onOpenPrivacyPolicy,
                modifier = Modifier.heightIn(min = 48.dp).testTag("footer_privacy_button")
            ) {
                Text("Privacy Policy")
            }
            TextButton(
                onClick = onOpenLicenses,
                modifier = Modifier.heightIn(min = 48.dp).testTag("footer_licenses_button")
            ) {
                Text("Open Source Licenses")
            }
            TextButton(
                onClick = onOpenAbout,
                modifier = Modifier.heightIn(min = 48.dp).testTag("footer_about_button")
            ) {
                Text("About Coinwise")
            }
        }
        Text(
            text = "COINWISE — SAVE TODAY. BUILD YOUR TOMORROW.",
            style = MaterialTheme.typography.labelSmall,
            color = ext.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AboutCoinwiseDialog(onDismiss: () -> Unit) {
    val ext = LocalCoinwiseColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Image(
                painter = painterResource(R.drawable.ic_coinwise_logo),
                contentDescription = "Coinwise Logo",
                modifier = Modifier.size(48.dp)
            )
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Coinwise v1.0", fontWeight = FontWeight.Bold)
                Text("Take Control. Spend Wisely.", style = MaterialTheme.typography.labelMedium, color = BluePrimary)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = "Coinwise is a privacy-focused, offline-first personal finance companion. All transactions, budgets, categories, and savings goals are stored exclusively in local device storage with optional PBKDF2 PIN, biometric lock, and AES-256-GCM encrypted backups.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.textSecondary
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun QuickSetupSheet(
    selectedCurrencyCode: String,
    isPinAlreadySet: Boolean,
    onDismiss: () -> Unit,
    onSelectCurrency: (String) -> Unit,
    onSetDisplayName: (String) -> Unit,
    onSetupPin: (String) -> Unit,
    onOptionalGoogleSignIn: () -> Unit,
    onFinish: () -> Unit
) {
    val ext = LocalCoinwiseColors.current
    val metrics = LocalCoinwiseMetrics.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var nameInput by remember { mutableStateOf("") }
    var enablePinNow by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(
                    horizontal = if (metrics.isNarrowMobile) 16.dp else 22.dp,
                    vertical = 10.dp
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Personalize Your Local Vault",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Everything stays offline on your device. You can adjust any setting anytime.",
                style = MaterialTheme.typography.bodySmall,
                color = ext.textSecondary
            )

            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("Your Name (optional)") },
                placeholder = { Text("e.g. Aarav") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Primary Currency", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("INR", "USD", "EUR", "GBP").forEach { code ->
                        val cfg = CurrencyFormatter.configFor(code)
                        FilterChip(
                            selected = selectedCurrencyCode == code,
                            onClick = { onSelectCurrency(code) },
                            label = { Text("${cfg.symbol} $code") }
                        )
                    }
                }
            }

            if (!isPinAlreadySet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Enable PIN App Lock", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("4–6 digit offline PIN with recovery code", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                        }
                    }
                    Switch(checked = enablePinNow, onCheckedChange = { enablePinNow = it; pinError = null })
                }

                if (enablePinNow) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            if (it.length <= 6 && it.all { c -> c.isDigit() }) {
                                pinInput = it
                                pinError = null
                            }
                        },
                        label = { Text("Enter 4–6 Digit PIN") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinError != null) {
                        Text(pinError!!, style = MaterialTheme.typography.bodySmall, color = ext.expense)
                    }
                }
            }

            OutlinedButton(
                onClick = onOptionalGoogleSignIn,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text("Sign in with Google (Optional)")
            }

            Button(
                onClick = {
                    if (enablePinNow && pinInput.length !in 4..6) {
                        pinError = "PIN must be 4 to 6 digits"
                        return@Button
                    }
                    if (nameInput.isNotBlank()) onSetDisplayName(nameInput)
                    if (enablePinNow && !isPinAlreadySet) onSetupPin(pinInput)
                    onFinish()
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("setup_enter_coinwise_button")
            ) {
                Text("Enter Coinwise", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
