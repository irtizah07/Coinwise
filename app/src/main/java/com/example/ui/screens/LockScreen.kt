package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.security.PinVerifyResult
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun LockScreen(
    pinLength: Int,
    isBiometricEnabled: Boolean,
    isBiometricSupported: Boolean,
    lockoutRemainingSeconds: Long,
    onVerifyPin: (String) -> PinVerifyResult,
    onRequestBiometric: () -> Unit,
    onRecoverPin: (code: String, newPin: String) -> Boolean
) {
    val ext = LocalCoinwiseColors.current
    val scope = rememberCoroutineScope()
    var enteredPin by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var showRecoverDialog by remember { mutableStateOf(false) }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(isBiometricEnabled, isBiometricSupported, lockoutRemainingSeconds) {
        if (isBiometricEnabled && isBiometricSupported && lockoutRemainingSeconds <= 0L) {
            onRequestBiometric()
        }
    }

    fun submitPin(pin: String) {
        when (val res = onVerifyPin(pin)) {
            PinVerifyResult.Success -> {
                enteredPin = ""
                statusMessage = null
            }
            is PinVerifyResult.Invalid -> {
                enteredPin = ""
                statusMessage = if (res.remainingBeforeLockout > 0) {
                    "Incorrect PIN (${res.remainingBeforeLockout} attempt(s) left before cooldown)"
                } else "Incorrect PIN"
                scope.launch {
                    repeat(4) { i ->
                        shakeOffset.animateTo(if (i % 2 == 0) 18f else -18f, tween(55))
                    }
                    shakeOffset.animateTo(0f, tween(55))
                }
            }
            is PinVerifyResult.LockedOut -> {
                enteredPin = ""
                statusMessage = "Too many attempts. Wait ${res.secondsRemaining}s."
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            val isLandscapeCompact = maxWidth >= 520.dp && maxHeight < 520.dp
            val isCompactHeight = maxHeight < 620.dp
            val isVeryCompactHeight = maxHeight < 520.dp
            val isVeryNarrow = maxWidth < 340.dp
            val keypadSize = when {
                isVeryCompactHeight -> 52.dp
                isCompactHeight || isVeryNarrow -> 58.dp
                else -> 68.dp
            }
            val logoSize = if (isCompactHeight) 52.dp else 72.dp
            val hPad = if (isVeryNarrow) 16.dp else 24.dp
            val vPad = if (isCompactHeight) 10.dp else 16.dp
            val rowSpacing = if (isCompactHeight) 8.dp else 12.dp

            val lockoutBanner = if (lockoutRemainingSeconds > 0L) {
                "Locked out for ${lockoutRemainingSeconds}s due to repeated incorrect guesses."
            } else statusMessage

            val headerAndDots: @Composable (Modifier) -> Unit = { mod ->
                Column(
                    modifier = mod,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 6.dp,
                        modifier = Modifier.size(logoSize)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_coinwise_logo),
                            contentDescription = "Coinwise Logo",
                            modifier = Modifier.padding(if (isCompactHeight) 6.dp else 8.dp)
                        )
                    }
                    Spacer(Modifier.height(if (isCompactHeight) 8.dp else 14.dp))
                    Text(
                        text = "Coinwise Vault Locked",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Enter your $pinLength-digit PIN to unlock local records",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(if (isCompactHeight) 12.dp else 22.dp))

                    Row(
                        modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(pinLength) { index ->
                            val filled = index < enteredPin.length
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (filled) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        1.5.dp,
                                        if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        CircleShape
                                    )
                            )
                        }
                    }

                    Spacer(Modifier.height(if (isCompactHeight) 8.dp else 14.dp))

                    Box(modifier = Modifier.heightIn(min = 28.dp), contentAlignment = Alignment.Center) {
                        if (lockoutBanner != null) {
                            Text(
                                text = lockoutBanner,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.expense,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            val keypadSection: @Composable (Modifier) -> Unit = { mod ->
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )
                Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(rowSpacing)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            row.forEach { digit ->
                                KeypadButton(
                                    label = digit,
                                    enabled = lockoutRemainingSeconds <= 0L,
                                    buttonSize = keypadSize,
                                    onClick = {
                                        if (enteredPin.length < pinLength) {
                                            val updated = enteredPin + digit
                                            enteredPin = updated
                                            if (updated.length == pinLength) {
                                                submitPin(updated)
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isBiometricEnabled && isBiometricSupported) {
                            Surface(
                                shape = CircleShape,
                                color = ext.subtleSurface,
                                modifier = Modifier
                                    .size(keypadSize)
                                    .clip(CircleShape)
                                    .clickable(enabled = lockoutRemainingSeconds <= 0L) { onRequestBiometric() }
                                    .testTag("biometric_unlock_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Fingerprint,
                                        contentDescription = "Unlock with Biometrics",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(if (isCompactHeight) 24.dp else 28.dp)
                                    )
                                }
                            }
                        } else {
                            Spacer(Modifier.size(keypadSize))
                        }

                        KeypadButton(
                            label = "0",
                            enabled = lockoutRemainingSeconds <= 0L,
                            buttonSize = keypadSize,
                            onClick = {
                                if (enteredPin.length < pinLength) {
                                    val updated = enteredPin + "0"
                                    enteredPin = updated
                                    if (updated.length == pinLength) {
                                        submitPin(updated)
                                    }
                                }
                            }
                        )

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .size(keypadSize)
                                .clip(CircleShape)
                                .clickable {
                                    if (enteredPin.isNotEmpty()) {
                                        enteredPin = enteredPin.dropLast(1)
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = "Backspace"
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = hPad, vertical = vPad),
                contentAlignment = Alignment.Center
            ) {
                if (isLandscapeCompact) {
                    Row(
                        modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            headerAndDots(Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            TextButton(
                                onClick = { showRecoverDialog = true },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Forgot PIN? Use Recovery Code")
                            }
                        }
                        keypadSection(Modifier.weight(1f).widthIn(max = 280.dp))
                    }
                } else {
                    Column(
                        modifier = Modifier.widthIn(max = 380.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        headerAndDots(Modifier.fillMaxWidth())
                        Spacer(Modifier.height(if (isCompactHeight) 6.dp else 10.dp))
                        keypadSection(Modifier.fillMaxWidth())
                        Spacer(Modifier.height(if (isCompactHeight) 10.dp else 18.dp))
                        TextButton(
                            onClick = { showRecoverDialog = true },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Forgot PIN? Use Recovery Code")
                        }
                    }
                }
            }
        }
    }

    if (showRecoverDialog) {
        var code by remember { mutableStateOf("") }
        var newPin by remember { mutableStateOf("") }
        var recError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showRecoverDialog = false },
            title = { Text("Recover PIN") },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .imePadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Enter the 12-character recovery code saved when you enabled your PIN, then set a new 4–6 digit PIN.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it.uppercase(); recError = null },
                        label = { Text("Recovery Code (XXXX-XXXX-XXXX)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = {
                            if (it.length <= 6 && it.all { c -> c.isDigit() }) {
                                newPin = it
                                recError = null
                            }
                        },
                        label = { Text("New PIN (4-6 digits)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (recError != null) {
                        Text(recError!!, style = MaterialTheme.typography.bodySmall, color = ext.expense)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newPin.length !in 4..6) {
                        recError = "New PIN must be 4 to 6 digits"
                    } else if (onRecoverPin(code, newPin)) {
                        showRecoverDialog = false
                    } else {
                        recError = "Recovery code does not match"
                    }
                }) { Text("Reset PIN") }
            },
            dismissButton = {
                TextButton(onClick = { showRecoverDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun KeypadButton(
    label: String,
    enabled: Boolean,
    buttonSize: Dp = 68.dp,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier
            .size(buttonSize)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag("keypad_$label")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
