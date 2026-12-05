package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.backup.BackupPreview
import com.example.data.local.BackupMetadataEntity
import com.example.ui.components.DateUtils
import com.example.ui.theme.GlassCard
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.LocalCoinwiseMetrics
import com.example.ui.viewmodel.CoinwiseUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupRestoreScreen(
    state: CoinwiseUiState,
    pendingPassphraseNeeded: Boolean,
    onToggleAutoBackup: (Boolean) -> Unit,
    onCreateSnapshotNow: () -> Unit,
    onRequestManualExportWithPassphrase: (String) -> Unit,
    onSelectBackupFileToRestore: () -> Unit,
    onSubmitRestorePassphrase: (String) -> Unit,
    onDismissPassphrasePrompt: () -> Unit,
    onInspectSnapshot: (BackupMetadataEntity) -> Unit,
    onConfirmRestorePreview: () -> Unit,
    onDismissRestorePreview: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalCoinwiseColors.current
    val metrics = LocalCoinwiseMetrics.current
    val containerMaxWidth = if (metrics.isWideLayout) metrics.multiColumnMaxWidth else metrics.singleColumnMaxWidth
    var showExportPassphraseDialog by remember { mutableStateOf(false) }

    val manualBackupCard: @Composable (Modifier) -> Unit = { cardMod ->
        GlassCard(modifier = cardMod.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Encrypted Manual Backup", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Protect your export with a passphrase (AES-256-GCM) and choose where to save it.",
                style = MaterialTheme.typography.bodySmall,
                color = ext.textSecondary
            )
            Spacer(Modifier.height(12.dp))
            if (metrics.windowWidth < 340.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { showExportPassphraseDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export")
                    }
                    OutlinedButton(
                        onClick = onSelectBackupFileToRestore,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Restore File")
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showExportPassphraseDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onSelectBackupFileToRestore,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Restore File", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }

    val autoSnapshotsCard: @Composable (Modifier) -> Unit = { cardMod ->
        GlassCard(modifier = cardMod.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Automatic Local Snapshots", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Keeps up to 30 Keystore-encrypted snapshots on device",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                }
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = state.preferences.autoBackupEnabled,
                    onCheckedChange = onToggleAutoBackup
                )
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onCreateSnapshotNow,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Create Local Snapshot Now")
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Backup & Restore", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = containerMaxWidth)
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = metrics.horizontalPadding,
                    vertical = metrics.verticalPadding
                ),
                verticalArrangement = Arrangement.spacedBy(metrics.itemSpacing + 4.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ext.warning.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = ext.warning)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Coinwise never uploads your financial records to any server. Uninstalling the app or losing this device deletes local snapshots unless you save an external encrypted backup file.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                if (metrics.isWideLayout) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(metrics.sectionSpacing)
                        ) {
                            manualBackupCard(Modifier.weight(1f).fillMaxHeight())
                            autoSnapshotsCard(Modifier.weight(1f).fillMaxHeight())
                        }
                    }
                } else {
                    item { manualBackupCard(Modifier) }
                    item { autoSnapshotsCard(Modifier) }
                }

                item {
                    Text(
                        text = "Snapshot History (${state.backupHistory.size}/30)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (state.backupHistory.isEmpty()) {
                    item {
                        Text(
                            text = "No backup snapshots created yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textSecondary
                        )
                    }
                } else {
                    val snapshotCols = if (metrics.isWideLayout) 2 else 1
                    items(state.backupHistory.chunked(snapshotCols)) { rowMetas ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(metrics.itemSpacing)
                        ) {
                            rowMetas.forEach { meta ->
                                GlassCard(modifier = Modifier.weight(1f), contentPadding = 14.dp) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (meta.isAutoSnapshot) "Local Auto Snapshot" else "Manual Encrypted Export",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = DateUtils.formatDateTime(meta.createdAtMillis),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ext.textSecondary
                                            )
                                            Text(
                                                text = "${meta.transactionCount} tx • ${meta.budgetCount} budgets • ${meta.goalCount} goals",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.textSecondary
                                            )
                                        }
                                        if (meta.isAutoSnapshot) {
                                            TextButton(
                                                onClick = { onInspectSnapshot(meta) },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Text("Preview")
                                            }
                                        }
                                    }
                                }
                            }
                            repeat(snapshotCols - rowMetas.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExportPassphraseDialog) {
        var passphrase by remember { mutableStateOf("") }
        var confirm by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showExportPassphraseDialog = false },
            title = { Text("Encrypt Backup File") },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .imePadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Enter a passphrase to encrypt this backup. You will need this same passphrase when restoring on another device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                    OutlinedTextField(
                        value = passphrase,
                        onValueChange = { passphrase = it; err = null },
                        label = { Text("Passphrase (min 4 chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirm,
                        onValueChange = { confirm = it; err = null },
                        label = { Text("Confirm Passphrase") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (err != null) Text(err!!, color = ext.expense, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    when {
                        passphrase.length < 4 -> err = "Use at least 4 characters"
                        passphrase != confirm -> err = "Passphrases do not match"
                        else -> {
                            showExportPassphraseDialog = false
                            onRequestManualExportWithPassphrase(passphrase)
                        }
                    }
                }) { Text("Choose Location") }
            },
            dismissButton = { TextButton(onClick = { showExportPassphraseDialog = false }) { Text("Cancel") } }
        )
    }

    if (pendingPassphraseNeeded) {
        var pwd by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = onDismissPassphrasePrompt,
            title = { Text("Enter Backup Passphrase") },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                ) {
                    OutlinedTextField(
                        value = pwd,
                        onValueChange = { pwd = it },
                        label = { Text("Passphrase") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = { if (pwd.isNotEmpty()) onSubmitRestorePassphrase(pwd) }) { Text("Decrypt & Preview") }
            },
            dismissButton = { TextButton(onClick = onDismissPassphrasePrompt) { Text("Cancel") } }
        )
    }

    state.pendingRestorePreview?.let { preview ->
        RestorePreviewDialog(
            preview = preview,
            onDismiss = onDismissRestorePreview,
            onConfirm = onConfirmRestorePreview
        )
    }
}

@Composable
private fun RestorePreviewDialog(
    preview: BackupPreview,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val ext = LocalCoinwiseColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Restore Backup Preview") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Created: ${DateUtils.formatDateTime(preview.createdAtMillis)}", style = MaterialTheme.typography.bodySmall)
                Text("Format Version: v${preview.formatVersion} • Currency: ${preview.currencyCode}", style = MaterialTheme.typography.bodySmall)
                Text(
                    "Integrity Checksum: ${if (preview.checksumValid) "Verified" else "FAILED"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (preview.checksumValid) ext.income else ext.expense
                )
                Text(
                    "Contains ${preview.transactionCount} transactions, ${preview.categoryCount} categories, ${preview.budgetCount} budgets, ${preview.goalCount} savings goals, and ${preview.recurringCount} recurring rules.",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (preview.isOlderThanLocalData) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ext.warning.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "Warning: You have newer transactions on this device than this backup. Restoring will replace current local data.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.warning,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = preview.checksumValid
            ) { Text("Restore Data") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
