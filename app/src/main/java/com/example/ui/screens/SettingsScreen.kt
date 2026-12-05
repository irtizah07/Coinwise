package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.CurrencyFormatter
import com.example.ui.theme.BlueBackground
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.CoinwiseThemeMode
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkPrimary
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GreenBackground
import com.example.ui.theme.GreenPrimary
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.LocalCoinwiseMetrics
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.WhiteBackground
import com.example.ui.theme.WhitePrimary
import com.example.ui.viewmodel.CoinwiseUiState
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: CoinwiseUiState,
    onSelectTheme: (CoinwiseThemeMode) -> Unit,
    onToggleNeon: (Boolean) -> Unit,
    onSelectCurrency: (String) -> Unit,
    onSetupPin: (String) -> Unit,
    onChangePin: (String, String) -> Boolean,
    onDisablePin: (String) -> Boolean,
    onRegenerateRecoveryCode: () -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onLockNow: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onBudgetThresholdChange: (Int) -> Unit,
    onGoogleSignIn: () -> Unit,
    onGoogleSignOut: () -> Unit,
    onOpenBackupRestore: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenRecurring: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenLicenses: () -> Unit,
    onReplayWelcome: () -> Unit,
    onDeleteAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    val metrics = LocalCoinwiseMetrics.current
    val containerMaxWidth = if (metrics.isWideLayout) metrics.multiColumnMaxWidth else metrics.singleColumnMaxWidth
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showSetupPinDialog by remember { mutableStateOf(false) }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var showDisablePinDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    val accountCard: @Composable (Modifier) -> Unit = { cardMod ->
        GlassCard(modifier = cardMod.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (state.googleUser?.photoUrl != null) {
                    AsyncImage(
                        model = state.googleUser.photoUrl,
                        contentDescription = "Google Profile Photo",
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Surface(
                        shape = CircleShape,
                        color = ext.subtleSurface,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.googleUser?.displayName ?: "Offline Mode Active",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = state.googleUser?.email
                            ?: "No account required. Financial data never leaves this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            if (state.googleUser == null) {
                OutlinedButton(
                    onClick = onGoogleSignIn,
                    enabled = !state.isAuthLoading,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("optional_google_signin_button")
                ) {
                    if (state.isAuthLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Sign in with Google (Optional Identity)")
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onGoogleSignOut,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Sign Out & Return to Pure Offline Mode")
                }
            }
        }
    }

    val appearanceCard: @Composable (Modifier) -> Unit = { cardMod ->
        GlassCard(modifier = cardMod.fillMaxWidth(), highlightNeon = true) {
            Text("Appearance & Themes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))

            val themes = listOf(
                Triple(CoinwiseThemeMode.COINWISE_BLUE, BluePrimary, BlueBackground),
                Triple(CoinwiseThemeMode.WHITE, WhitePrimary, WhiteBackground),
                Triple(CoinwiseThemeMode.DARK, DarkPrimary, DarkBackground),
                Triple(CoinwiseThemeMode.GREEN, GreenPrimary, GreenBackground)
            )
            val themeCols = if (metrics.isNarrowMobile) 1 else 2
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                themes.chunked(themeCols).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { (mode, pColor, bColor) ->
                            val isSel = state.preferences.themeMode == mode
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ext.subtleSurface,
                                border = if (isSel) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectTheme(mode) }
                                    .testTag("theme_${mode.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(bColor)
                                            .border(4.dp, pColor, CircleShape)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            mode.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (mode == CoinwiseThemeMode.COINWISE_BLUE) {
                                            Text("Default", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    if (isSel) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Neon State", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("Glowing borders, highlights & chart luminescence", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = state.preferences.neonStateEnabled,
                    onCheckedChange = onToggleNeon,
                    modifier = Modifier.testTag("neon_state_switch")
                )
            }
        }
    }

    val securityCard: @Composable (Modifier) -> Unit = { cardMod ->
        GlassCard(modifier = cardMod.fillMaxWidth()) {
            Text("Security & App Lock", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))

            if (!state.securityState.isPinEnabled) {
                SettingsActionRow(
                    icon = Icons.Rounded.Lock,
                    title = "Set 4–6 Digit PIN Lock",
                    subtitle = "Protect local ledger on launch with recovery code",
                    onClick = { showSetupPinDialog = true },
                    testTag = "setup_pin_row"
                )
            } else {
                SettingsActionRow(
                    icon = Icons.Rounded.Lock,
                    title = "Change PIN",
                    subtitle = "Currently ${state.securityState.pinLength}-digit PIN protected",
                    onClick = { showChangePinDialog = true }
                )
                SettingsActionRow(
                    icon = Icons.Rounded.Key,
                    title = "Regenerate Recovery Code",
                    subtitle = "Create a fresh backup code to reset a forgotten PIN",
                    onClick = onRegenerateRecoveryCode
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Fingerprint, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Biometric Unlock", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (state.isBiometricSupported) "Fingerprint & Face unlock with PIN fallback"
                                else "Biometric hardware not enrolled on this device",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textSecondary
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = state.securityState.isBiometricEnabled,
                        onCheckedChange = onToggleBiometric,
                        enabled = state.isBiometricSupported
                    )
                }
                Spacer(Modifier.height(6.dp))
                if (metrics.windowWidth < 340.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onLockNow,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) { Text("Lock Now") }
                        OutlinedButton(
                            onClick = { showDisablePinDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.expense),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) { Text("Disable PIN") }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onLockNow,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text("Lock Now", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        OutlinedButton(
                            onClick = { showDisablePinDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.expense),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text("Disable PIN", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    }
                }
            }
        }
    }

    val preferencesCard: @Composable (Modifier) -> Unit = { cardMod ->
        GlassCard(modifier = cardMod.fillMaxWidth()) {
            Text("Preferences & Alerts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            val cur = CurrencyFormatter.configFor(state.preferences.currencyCode)
            SettingsActionRow(
                icon = Icons.Rounded.CurrencyExchange,
                title = "Currency",
                subtitle = "${cur.name} (${cur.code} ${cur.symbol})",
                onClick = { showCurrencyDialog = true },
                testTag = "currency_row"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Budget & Recurring Alerts", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("Warn when spending hits ${state.preferences.budgetAlertThresholdPercent}%", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = state.preferences.notificationsEnabled,
                    onCheckedChange = onToggleNotifications
                )
            }
            if (state.preferences.notificationsEnabled) {
                Slider(
                    value = state.preferences.budgetAlertThresholdPercent.toFloat(),
                    onValueChange = { onBudgetThresholdChange(it.roundToInt()) },
                    valueRange = 50f..95f,
                    steps = 8
                )
            }
        }
    }

    val dataCard: @Composable (Modifier) -> Unit = { cardMod ->
        GlassCard(modifier = cardMod.fillMaxWidth()) {
            Text("Data, Backups & Organization", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            SettingsActionRow(
                icon = Icons.Rounded.Backup,
                title = "Backup & Restore",
                subtitle = "${state.backupHistory.size} snapshot(s) • Encrypted local & manual export",
                onClick = onOpenBackupRestore,
                testTag = "backup_restore_row"
            )
            SettingsActionRow(
                icon = Icons.Rounded.FileDownload,
                title = "Export CSV",
                subtitle = "Save transaction history as a spreadsheet CSV file",
                onClick = onExportCsv,
                testTag = "export_csv_row"
            )
            SettingsActionRow(
                icon = Icons.Rounded.Category,
                title = "Custom Categories",
                subtitle = "Create, rename, or remove income & expense categories",
                onClick = onOpenCategories
            )
            SettingsActionRow(
                icon = Icons.Rounded.Repeat,
                title = "Recurring Transactions",
                subtitle = "${state.recurringTransactions.size} schedule(s) • Salary, rent, bills",
                onClick = onOpenRecurring
            )
        }
    }

    val aboutCard: @Composable (Modifier) -> Unit = { cardMod ->
        GlassCard(modifier = cardMod.fillMaxWidth()) {
            Text("Privacy, Licenses & About", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            SettingsActionRow(
                icon = Icons.Rounded.Policy,
                title = "Privacy Policy",
                subtitle = "How local storage, encryption, and optional sign-in work",
                onClick = onOpenPrivacyPolicy,
                testTag = "privacy_policy_row"
            )
            SettingsActionRow(
                icon = Icons.Rounded.Gavel,
                title = "Open Source Licenses",
                subtitle = "Third-party libraries, fonts, and license notices",
                onClick = onOpenLicenses,
                testTag = "licenses_row"
            )
            SettingsActionRow(
                icon = Icons.Rounded.AutoAwesome,
                title = "Replay Welcome Tour",
                subtitle = "Revisit the Coinwise animated welcome & onboarding guide",
                onClick = onReplayWelcome,
                testTag = "replay_welcome_row"
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_coinwise_logo),
                    contentDescription = "Coinwise Logo",
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Coinwise", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Take Control. Spend Wisely.", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                    Text("Version 1.0 • Offline-First Local Vault", style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                }
            }
            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = { showDeleteConfirmDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.expense),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Delete All Application Data")
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = containerMaxWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = metrics.horizontalPadding,
                end = metrics.horizontalPadding,
                top = metrics.verticalPadding,
                bottom = 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(metrics.sectionSpacing)
        ) {
            item {
                Column {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Themes, local security, backups & privacy",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                }
            }

            if (metrics.isWideLayout) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(metrics.sectionSpacing)
                    ) {
                        accountCard(Modifier.weight(1f).fillMaxHeight())
                        preferencesCard(Modifier.weight(1f).fillMaxHeight())
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(metrics.sectionSpacing)
                    ) {
                        appearanceCard(Modifier.weight(1f).fillMaxHeight())
                        securityCard(Modifier.weight(1f).fillMaxHeight())
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(metrics.sectionSpacing)
                    ) {
                        dataCard(Modifier.weight(1f).fillMaxHeight())
                        aboutCard(Modifier.weight(1f).fillMaxHeight())
                    }
                }
            } else {
                item { accountCard(Modifier) }
                item { appearanceCard(Modifier) }
                item { securityCard(Modifier) }
                item { preferencesCard(Modifier) }
                item { dataCard(Modifier) }
                item { aboutCard(Modifier) }
            }
        }
    }

    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text("Select Currency") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CurrencyFormatter.supportedCurrencies.forEach { cur ->
                        val isSel = cur.code == state.preferences.currencyCode
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectCurrency(cur.code)
                                    showCurrencyDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${cur.name} (${cur.code})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(cur.symbol, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCurrencyDialog = false }) { Text("Close") } }
        )
    }

    if (showSetupPinDialog) {
        var pin by remember { mutableStateOf("") }
        var confirm by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showSetupPinDialog = false },
            title = { Text("Create 4–6 Digit PIN") },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .imePadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) { pin = it; err = null } },
                        label = { Text("Enter PIN (4-6 digits)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirm,
                        onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) { confirm = it; err = null } },
                        label = { Text("Confirm PIN") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (err != null) Text(err!!, color = ext.expense, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    when {
                        pin.length !in 4..6 -> err = "PIN must be 4 to 6 digits"
                        pin != confirm -> err = "PINs do not match"
                        else -> {
                            onSetupPin(pin)
                            showSetupPinDialog = false
                        }
                    }
                }) { Text("Enable PIN") }
            },
            dismissButton = { TextButton(onClick = { showSetupPinDialog = false }) { Text("Cancel") } }
        )
    }

    if (showChangePinDialog) {
        var oldPin by remember { mutableStateOf("") }
        var newPin by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showChangePinDialog = false },
            title = { Text("Change PIN") },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .imePadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = oldPin,
                        onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) { oldPin = it; err = null } },
                        label = { Text("Current PIN") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) { newPin = it; err = null } },
                        label = { Text("New PIN (4-6 digits)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (err != null) Text(err!!, color = ext.expense, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newPin.length !in 4..6) err = "New PIN must be 4 to 6 digits"
                    else if (onChangePin(oldPin, newPin)) showChangePinDialog = false
                    else err = "Current PIN is incorrect"
                }) { Text("Update") }
            },
            dismissButton = { TextButton(onClick = { showChangePinDialog = false }) { Text("Cancel") } }
        )
    }

    if (showDisablePinDialog) {
        var pin by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showDisablePinDialog = false },
            title = { Text("Disable PIN Lock") },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .imePadding(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) { pin = it; err = null } },
                        label = { Text("Current PIN") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (err != null) Text(err!!, color = ext.expense, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onDisablePin(pin)) showDisablePinDialog = false
                        else err = "Incorrect PIN"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ext.expense)
                ) { Text("Disable") }
            },
            dismissButton = { TextButton(onClick = { showDisablePinDialog = false }) { Text("Cancel") } }
        )
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Erase All Local Data?") },
            text = {
                Text("This permanently deletes all transactions, budgets, savings goals, recurring rules, PIN settings, and local snapshots from this device. Export a backup first if you want to keep a copy.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAllData()
                        showDeleteConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ext.expense)
                ) { Text("Erase Everything") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirmDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String? = null
) {
    val ext = LocalCoinwiseColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textSecondary)
    }
}
