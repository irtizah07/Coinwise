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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassCard
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.LocalCoinwiseMetrics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val ext = LocalCoinwiseColors.current
    val metrics = LocalCoinwiseMetrics.current
    val containerMaxWidth = if (metrics.isWideLayout) metrics.multiColumnMaxWidth else metrics.singleColumnMaxWidth
    val cols = if (metrics.isWideLayout) 2 else 1

    val sections = listOf(
        "1. Local-Only Financial Data Storage" to
            "All transactions, categories, budgets, savings goals, recurring schedules, and preferences in Coinwise are stored exclusively on your device inside a local Room SQLite database. Financial records are never uploaded to Firebase Firestore, cloud databases, or external servers.",
        "2. Zero Financial Tracking or Advertising" to
            "Coinwise contains no advertising SDKs, no behavioral analytics trackers, and no third-party access to your financial ledger. All statistics, charts, monthly reports, and smart financial insights are computed 100% locally on your device.",
        "3. Encryption & Device Security" to
            "Your 4–6 digit PIN is never stored in plain text; it is salted and hashed using PBKDF2-HMAC-SHA256 (100,000 iterations) with brute-force lockout protection. Biometric unlocking uses Android's native BiometricPrompt API. Automatic local snapshots are encrypted using AES-256-GCM backed by the Android Keystore. Manual export backups are encrypted using AES-256-GCM with a key derived from your chosen passphrase.",
        "4. Optional Google Sign-In Disclosure" to
            "Coinwise operates fully offline without requiring any account. If you optionally choose to sign in with Google in Settings, Jetpack Credential Manager and Firebase Authentication exchange authentication tokens with Google to display your profile name, email, and avatar locally. Even when signed in, your financial records are never transmitted or synced to the cloud.",
        "5. Backups & App Uninstallation" to
            "Automatic local snapshots (up to 30 rolling snapshots) live inside private app storage. Uninstalling Coinwise or losing/resetting your device permanently deletes private app data and Keystore keys. To preserve your records across devices or reinstalls, export an encrypted manual backup file (.cwbackup) or CSV to a folder or drive you control.",
        "6. Deleting Your Data" to
            "You can erase all local transactions, budgets, goals, snapshots, preferences, and PIN security records at any time from Settings → Delete All Application Data."
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Privacy Policy", maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
                verticalArrangement = Arrangement.spacedBy(metrics.itemSpacing + 2.dp)
            ) {
                item {
                    Text(
                        text = "Coinwise Privacy Commitment",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Last updated: December 2026 • Accurate to actual app behavior",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                }
                items(sections.chunked(cols)) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(metrics.itemSpacing)
                    ) {
                        rowItems.forEach { (title, body) ->
                            GlassCard(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                Text(body, style = MaterialTheme.typography.bodyMedium, color = ext.textSecondary)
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

private data class OpenSourceLibraryInfo(
    val name: String,
    val copyright: String,
    val license: String,
    val notes: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpenSourceLicensesScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val ext = LocalCoinwiseColors.current
    val metrics = LocalCoinwiseMetrics.current
    val containerMaxWidth = if (metrics.isWideLayout) metrics.multiColumnMaxWidth else metrics.singleColumnMaxWidth
    val cols = if (metrics.isWideLayout) 2 else 1

    val libraries = listOf(
        OpenSourceLibraryInfo(
            name = "AndroidX Jetpack (Compose, Material 3, Room, Biometric, DataStore, Navigation, Core KTX, Lifecycle)",
            copyright = "Copyright © The Android Open Source Project",
            license = "Apache License, Version 2.0",
            notes = "Licensed under the Apache License, Version 2.0 (https://www.apache.org/licenses/LICENSE-2.0)."
        ),
        OpenSourceLibraryInfo(
            name = "AndroidX Credentials & Google Identity (Credential Manager, GoogleId)",
            copyright = "Copyright © Google LLC",
            license = "Apache License, Version 2.0",
            notes = "Used exclusively for optional Google Sign-In authentication."
        ),
        OpenSourceLibraryInfo(
            name = "Firebase Android SDK (firebase-auth)",
            copyright = "Copyright © Google LLC",
            license = "Apache License, Version 2.0",
            notes = "Used exclusively for optional Google Sign-In authentication."
        ),
        OpenSourceLibraryInfo(
            name = "Kotlin Standard Library & KotlinX Coroutines",
            copyright = "Copyright © 2010–2026 JetBrains s.r.o. and Kotlin Programming Language contributors",
            license = "Apache License, Version 2.0",
            notes = "Licensed under the Apache License, Version 2.0."
        ),
        OpenSourceLibraryInfo(
            name = "Coil (coil-compose)",
            copyright = "Copyright © Coil Contributors",
            license = "Apache License, Version 2.0",
            notes = "Used for optional Google profile avatar rendering."
        ),
        OpenSourceLibraryInfo(
            name = "Plus Jakarta Sans Font",
            copyright = "Copyright © Tokotype",
            license = "SIL Open Font License, Version 1.1",
            notes = "Bundled locally in app resources for display typography."
        ),
        OpenSourceLibraryInfo(
            name = "Inter Font",
            copyright = "Copyright © The Inter Project Authors",
            license = "SIL Open Font License, Version 1.1",
            notes = "Bundled locally in app resources for body typography."
        ),
        OpenSourceLibraryInfo(
            name = "JetBrains Mono Font",
            copyright = "Copyright © JetBrains s.r.o.",
            license = "SIL Open Font License, Version 1.1",
            notes = "Bundled locally in app resources for tabular financial figures."
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Open Source Licenses", maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
                verticalArrangement = Arrangement.spacedBy(metrics.itemSpacing + 2.dp)
            ) {
                items(libraries.chunked(cols)) { rowLibs ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(metrics.itemSpacing)
                    ) {
                        rowLibs.forEach { lib ->
                            GlassCard(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                Text(lib.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(lib.license, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(lib.copyright, style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                                Spacer(Modifier.height(4.dp))
                                Text(lib.notes, style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                            }
                        }
                        repeat(cols - rowLibs.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
