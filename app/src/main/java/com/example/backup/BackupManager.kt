package com.example.backup

import android.content.Context
import android.net.Uri
import com.example.data.local.BackupMetadataEntity
import com.example.data.local.BudgetEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.CoinwiseRepository
import com.example.data.local.PaymentMethod
import com.example.data.local.RecurrenceFrequency
import com.example.data.local.RecurringTransactionEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.data.preferences.PreferencesRepository
import com.example.data.preferences.UserPreferences
import com.example.domain.CurrencyFormatter
import com.example.security.CryptoManager
import com.example.ui.theme.CoinwiseThemeMode
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BackupPayload(
    val formatVersion: Int,
    val createdAtMillis: Long,
    val checksumSha256: String,
    val preferences: UserPreferences,
    val categories: List<CategoryEntity>,
    val transactions: List<TransactionEntity>,
    val budgets: List<BudgetEntity>,
    val goals: List<SavingsGoalEntity>,
    val recurring: List<RecurringTransactionEntity>
)

data class BackupPreview(
    val formatVersion: Int,
    val createdAtMillis: Long,
    val transactionCount: Int,
    val categoryCount: Int,
    val budgetCount: Int,
    val goalCount: Int,
    val recurringCount: Int,
    val currencyCode: String,
    val checksumValid: Boolean,
    val isOlderThanLocalData: Boolean,
    val payload: BackupPayload
)

class BackupManager(
    private val context: Context,
    private val repository: CoinwiseRepository,
    private val preferencesRepository: PreferencesRepository
) {
    companion object {
        private const val BACKUP_FORMAT_VERSION = 1
        private const val MAGIC_PASSPHRASE = "CWBAK_P1:"
        private const val MAGIC_KEYSTORE = "CWBAK_K1:"
        private const val MAX_AUTO_SNAPSHOTS = 30
    }

    private fun snapshotsDir(): File = File(context.filesDir, "backups").apply { mkdirs() }

    suspend fun createLocalAutoSnapshot(): Result<BackupMetadataEntity> {
        return try {
            val payloadJson = buildPayloadJson()
            val plainBytes = payloadJson.toString().toByteArray(Charsets.UTF_8)
            val encrypted = CryptoManager.encryptWithKeystore(plainBytes)
            val envelope = MAGIC_KEYSTORE.toByteArray(Charsets.UTF_8) + encrypted

            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "coinwise_auto_$stamp.cwsnap"
            val file = File(snapshotsDir(), fileName)
            file.writeBytes(envelope)

            val txCount = payloadJson.getJSONArray("transactions").length()
            val budgetCount = payloadJson.getJSONArray("budgets").length()
            val goalCount = payloadJson.getJSONArray("goals").length()
            val checksum = payloadJson.getString("checksumSha256")

            val meta = BackupMetadataEntity(
                fileName = fileName,
                filePath = file.absolutePath,
                createdAtMillis = System.currentTimeMillis(),
                transactionCount = txCount,
                budgetCount = budgetCount,
                goalCount = goalCount,
                sizeBytes = file.length(),
                isAutoSnapshot = true,
                checksumSha256 = checksum
            )
            val id = repository.recordBackupMetadata(meta)
            pruneOldAutoSnapshots()
            Result.success(meta.copy(id = id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun pruneOldAutoSnapshots() {
        val all = repository.getAutoSnapshotsDesc()
        if (all.size <= MAX_AUTO_SNAPSHOTS) return
        val excess = all.drop(MAX_AUTO_SNAPSHOTS)
        for (old in excess) {
            runCatching { File(old.filePath).delete() }
            repository.deleteBackupMetadata(old.id)
        }
    }

    suspend fun exportEncryptedBackupToUri(uri: Uri, passphrase: String): Result<Int> {
        if (passphrase.length < 4) {
            return Result.failure(IllegalArgumentException("Passphrase must be at least 4 characters"))
        }
        return try {
            val payloadJson = buildPayloadJson()
            val plainBytes = payloadJson.toString().toByteArray(Charsets.UTF_8)
            val encrypted = CryptoManager.encryptWithPassphrase(plainBytes, passphrase)
            val envelope = MAGIC_PASSPHRASE.toByteArray(Charsets.UTF_8) + encrypted

            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(envelope)
                out.flush()
            } ?: return Result.failure(IllegalStateException("Unable to open destination file"))

            val txCount = payloadJson.getJSONArray("transactions").length()
            val budgetCount = payloadJson.getJSONArray("budgets").length()
            val goalCount = payloadJson.getJSONArray("goals").length()
            val checksum = payloadJson.getString("checksumSha256")

            repository.recordBackupMetadata(
                BackupMetadataEntity(
                    fileName = "manual_export_${System.currentTimeMillis()}.cwbackup",
                    filePath = uri.toString(),
                    createdAtMillis = System.currentTimeMillis(),
                    transactionCount = txCount,
                    budgetCount = budgetCount,
                    goalCount = goalCount,
                    sizeBytes = envelope.size.toLong(),
                    isAutoSnapshot = false,
                    checksumSha256 = checksum
                )
            )
            Result.success(txCount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun inspectBackupUri(uri: Uri, passphrase: String?): Result<BackupPreview> {
        return try {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return Result.failure(IllegalStateException("Unable to read selected backup file"))
            inspectBackupBytes(bytes, passphrase)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun inspectSnapshot(meta: BackupMetadataEntity): Result<BackupPreview> {
        return try {
            val file = File(meta.filePath)
            if (!file.exists()) {
                return Result.failure(IllegalStateException("Snapshot file no longer exists on device"))
            }
            inspectBackupBytes(file.readBytes(), null)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun inspectBackupBytes(bytes: ByteArray, passphrase: String?): Result<BackupPreview> {
        return try {
            val prefixPass = MAGIC_PASSPHRASE.toByteArray(Charsets.UTF_8)
            val prefixKs = MAGIC_KEYSTORE.toByteArray(Charsets.UTF_8)

            val plainBytes = when {
                bytes.size > prefixPass.size && bytes.copyOfRange(0, prefixPass.size).contentEquals(prefixPass) -> {
                    val pwd = passphrase?.takeIf { it.isNotEmpty() }
                        ?: return Result.failure(IllegalArgumentException("PASSPHRASE_REQUIRED"))
                    val enc = bytes.copyOfRange(prefixPass.size, bytes.size)
                    CryptoManager.decryptWithPassphrase(enc, pwd)
                }
                bytes.size > prefixKs.size && bytes.copyOfRange(0, prefixKs.size).contentEquals(prefixKs) -> {
                    val enc = bytes.copyOfRange(prefixKs.size, bytes.size)
                    CryptoManager.decryptWithKeystore(enc)
                }
                else -> return Result.failure(IllegalArgumentException("Invalid or unsupported Coinwise backup file format"))
            }

            val json = JSONObject(String(plainBytes, Charsets.UTF_8))
            val version = json.optInt("formatVersion", -1)
            if (version != BACKUP_FORMAT_VERSION) {
                return Result.failure(IllegalArgumentException("Unsupported backup version: $version"))
            }
            val payload = parsePayloadJson(json)
            val expectedChecksum = json.optString("checksumSha256", "")
            val actualChecksum = computeDataChecksum(json)
            val checksumValid = expectedChecksum.isNotEmpty() && expectedChecksum == actualChecksum

            val latestLocalTx = repository.getAllTransactionsOnce().maxOfOrNull { it.createdAtMillis } ?: 0L
            val isOlder = latestLocalTx > payload.createdAtMillis

            Result.success(
                BackupPreview(
                    formatVersion = version,
                    createdAtMillis = payload.createdAtMillis,
                    transactionCount = payload.transactions.size,
                    categoryCount = payload.categories.size,
                    budgetCount = payload.budgets.size,
                    goalCount = payload.goals.size,
                    recurringCount = payload.recurring.size,
                    currencyCode = payload.preferences.currencyCode,
                    checksumValid = checksumValid,
                    isOlderThanLocalData = isOlder,
                    payload = payload
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreFromPreview(preview: BackupPreview): Result<Unit> {
        return try {
            if (!preview.checksumValid) {
                return Result.failure(IllegalStateException("Backup integrity checksum mismatch. File may be corrupted."))
            }
            val p = preview.payload
            repository.replaceAllFinancialData(
                categories = p.categories,
                transactions = p.transactions,
                budgets = p.budgets,
                goals = p.goals,
                recurring = p.recurring
            )
            preferencesRepository.setThemeMode(p.preferences.themeMode)
            preferencesRepository.setNeonStateEnabled(p.preferences.neonStateEnabled)
            preferencesRepository.setCurrencyCode(p.preferences.currencyCode)
            preferencesRepository.setNotificationsEnabled(p.preferences.notificationsEnabled)
            preferencesRepository.setBudgetAlertThreshold(p.preferences.budgetAlertThresholdPercent)
            preferencesRepository.setAutoBackupEnabled(p.preferences.autoBackupEnabled)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun exportCsvToUri(uri: Uri, currencyCode: String): Result<Int> {
        return try {
            val txs = repository.getAllTransactionsOnce()
            val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val sb = StringBuilder()
            sb.appendLine("ID,Date,Title,Type,Category,Amount ($currencyCode),Payment Method,Notes")
            for (tx in txs) {
                val dateStr = dateFmt.format(Date(tx.dateEpochMillis))
                val amountFormatted = CurrencyFormatter.minorToEditString(tx.amountMinor, currencyCode)
                sb.appendLine(
                    listOf(
                        tx.id.toString(),
                        csvEscape(dateStr),
                        csvEscape(tx.title),
                        csvEscape(tx.type.label),
                        csvEscape(tx.categoryName),
                        amountFormatted,
                        csvEscape(tx.paymentMethod.label),
                        csvEscape(tx.notes)
                    ).joinToString(",")
                )
            }
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(sb.toString().toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: return Result.failure(IllegalStateException("Could not open CSV destination"))
            Result.success(txs.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun csvEscape(raw: String): String {
        val needsQuote = raw.contains(',') || raw.contains('"') || raw.contains('\n')
        val escaped = raw.replace("\"", "\"\"")
        return if (needsQuote) "\"$escaped\"" else escaped
    }

    private suspend fun buildPayloadJson(): JSONObject {
        val prefs = preferencesRepository.getSnapshot()
        val categories = repository.getAllCategoriesOnce()
        val transactions = repository.getAllTransactionsOnce()
        val budgets = repository.getAllBudgetsOnce()
        val goals = repository.getAllGoalsOnce()
        val recurring = repository.getAllRecurringOnce()

        val root = JSONObject().apply {
            put("app", "Coinwise")
            put("formatVersion", BACKUP_FORMAT_VERSION)
            put("createdAtMillis", System.currentTimeMillis())
            put("preferences", JSONObject().apply {
                put("themeMode", prefs.themeMode.name)
                put("neonStateEnabled", prefs.neonStateEnabled)
                put("currencyCode", prefs.currencyCode)
                put("notificationsEnabled", prefs.notificationsEnabled)
                put("budgetAlertThresholdPercent", prefs.budgetAlertThresholdPercent)
                put("autoBackupEnabled", prefs.autoBackupEnabled)
            })
            put("categories", JSONArray().apply {
                categories.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("name", c.name)
                        put("type", c.type.name)
                        put("iconKey", c.iconKey)
                        put("colorHex", c.colorHex)
                        put("isCustom", c.isCustom)
                    })
                }
            })
            put("transactions", JSONArray().apply {
                transactions.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("title", t.title)
                        put("amountMinor", t.amountMinor)
                        put("type", t.type.name)
                        put("categoryId", t.categoryId)
                        put("categoryName", t.categoryName)
                        put("categoryIcon", t.categoryIcon)
                        put("categoryColorHex", t.categoryColorHex)
                        put("dateEpochMillis", t.dateEpochMillis)
                        put("paymentMethod", t.paymentMethod.name)
                        put("notes", t.notes)
                        put("recurringId", t.recurringId ?: JSONObject.NULL)
                        put("createdAtMillis", t.createdAtMillis)
                    })
                }
            })
            put("budgets", JSONArray().apply {
                budgets.forEach { b ->
                    put(JSONObject().apply {
                        put("id", b.id)
                        put("categoryId", b.categoryId ?: JSONObject.NULL)
                        put("categoryName", b.categoryName)
                        put("monthKey", b.monthKey)
                        put("limitMinor", b.limitMinor)
                        put("createdAtMillis", b.createdAtMillis)
                    })
                }
            })
            put("goals", JSONArray().apply {
                goals.forEach { g ->
                    put(JSONObject().apply {
                        put("id", g.id)
                        put("title", g.title)
                        put("targetMinor", g.targetMinor)
                        put("savedMinor", g.savedMinor)
                        put("targetDateMillis", g.targetDateMillis ?: JSONObject.NULL)
                        put("iconKey", g.iconKey)
                        put("colorHex", g.colorHex)
                        put("createdAtMillis", g.createdAtMillis)
                    })
                }
            })
            put("recurring", JSONArray().apply {
                recurring.forEach { r ->
                    put(JSONObject().apply {
                        put("id", r.id)
                        put("title", r.title)
                        put("amountMinor", r.amountMinor)
                        put("type", r.type.name)
                        put("categoryId", r.categoryId)
                        put("categoryName", r.categoryName)
                        put("categoryIcon", r.categoryIcon)
                        put("categoryColorHex", r.categoryColorHex)
                        put("paymentMethod", r.paymentMethod.name)
                        put("frequency", r.frequency.name)
                        put("nextDueEpochMillis", r.nextDueEpochMillis)
                        put("isActive", r.isActive)
                        put("notes", r.notes)
                        put("createdAtMillis", r.createdAtMillis)
                    })
                }
            })
        }
        root.put("checksumSha256", computeDataChecksum(root))
        return root
    }

    private fun computeDataChecksum(root: JSONObject): String {
        val canonical = buildString {
            append(root.optInt("formatVersion"))
            append('|')
            append(root.optLong("createdAtMillis"))
            append('|')
            append(root.optJSONArray("categories")?.toString().orEmpty())
            append('|')
            append(root.optJSONArray("transactions")?.toString().orEmpty())
            append('|')
            append(root.optJSONArray("budgets")?.toString().orEmpty())
            append('|')
            append(root.optJSONArray("goals")?.toString().orEmpty())
            append('|')
            append(root.optJSONArray("recurring")?.toString().orEmpty())
        }
        return CryptoManager.sha256Hex(canonical.toByteArray(Charsets.UTF_8))
    }

    private fun parsePayloadJson(root: JSONObject): BackupPayload {
        val prefObj = root.optJSONObject("preferences") ?: JSONObject()
        val themeMode = CoinwiseThemeMode.entries.firstOrNull {
            it.name == prefObj.optString("themeMode")
        } ?: CoinwiseThemeMode.COINWISE_BLUE

        val prefs = UserPreferences(
            themeMode = themeMode,
            neonStateEnabled = prefObj.optBoolean("neonStateEnabled", false),
            currencyCode = prefObj.optString("currencyCode", "INR"),
            notificationsEnabled = prefObj.optBoolean("notificationsEnabled", true),
            budgetAlertThresholdPercent = prefObj.optInt("budgetAlertThresholdPercent", 80),
            autoBackupEnabled = prefObj.optBoolean("autoBackupEnabled", true)
        )

        val categories = buildList {
            val arr = root.optJSONArray("categories") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    CategoryEntity(
                        id = o.optLong("id"),
                        name = o.getString("name"),
                        type = TransactionType.entries.firstOrNull { it.name == o.optString("type") }
                            ?: TransactionType.EXPENSE,
                        iconKey = o.optString("iconKey", "category"),
                        colorHex = o.optLong("colorHex", 0xFF64748B),
                        isCustom = o.optBoolean("isCustom", false)
                    )
                )
            }
        }

        val transactions = buildList {
            val arr = root.optJSONArray("transactions") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    TransactionEntity(
                        id = o.optLong("id"),
                        title = o.getString("title"),
                        amountMinor = o.getLong("amountMinor"),
                        type = TransactionType.entries.firstOrNull { it.name == o.optString("type") }
                            ?: TransactionType.EXPENSE,
                        categoryId = o.optLong("categoryId"),
                        categoryName = o.optString("categoryName", "Other"),
                        categoryIcon = o.optString("categoryIcon", "category"),
                        categoryColorHex = o.optLong("categoryColorHex", 0xFF64748B),
                        dateEpochMillis = o.getLong("dateEpochMillis"),
                        paymentMethod = PaymentMethod.entries.firstOrNull { it.name == o.optString("paymentMethod") }
                            ?: PaymentMethod.OTHER,
                        notes = o.optString("notes", ""),
                        recurringId = if (o.isNull("recurringId")) null else o.optLong("recurringId"),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
            }
        }

        val budgets = buildList {
            val arr = root.optJSONArray("budgets") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    BudgetEntity(
                        id = o.optLong("id"),
                        categoryId = if (o.isNull("categoryId")) null else o.optLong("categoryId"),
                        categoryName = o.getString("categoryName"),
                        monthKey = o.getString("monthKey"),
                        limitMinor = o.getLong("limitMinor"),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
            }
        }

        val goals = buildList {
            val arr = root.optJSONArray("goals") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    SavingsGoalEntity(
                        id = o.optLong("id"),
                        title = o.getString("title"),
                        targetMinor = o.getLong("targetMinor"),
                        savedMinor = o.optLong("savedMinor", 0L),
                        targetDateMillis = if (o.isNull("targetDateMillis")) null else o.optLong("targetDateMillis"),
                        iconKey = o.optString("iconKey", "savings"),
                        colorHex = o.optLong("colorHex", 0xFF2563EB),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
            }
        }

        val recurring = buildList {
            val arr = root.optJSONArray("recurring") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    RecurringTransactionEntity(
                        id = o.optLong("id"),
                        title = o.getString("title"),
                        amountMinor = o.getLong("amountMinor"),
                        type = TransactionType.entries.firstOrNull { it.name == o.optString("type") }
                            ?: TransactionType.EXPENSE,
                        categoryId = o.optLong("categoryId"),
                        categoryName = o.optString("categoryName", "Other"),
                        categoryIcon = o.optString("categoryIcon", "category"),
                        categoryColorHex = o.optLong("categoryColorHex", 0xFF64748B),
                        paymentMethod = PaymentMethod.entries.firstOrNull { it.name == o.optString("paymentMethod") }
                            ?: PaymentMethod.OTHER,
                        frequency = RecurrenceFrequency.entries.firstOrNull { it.name == o.optString("frequency") }
                            ?: RecurrenceFrequency.MONTHLY,
                        nextDueEpochMillis = o.getLong("nextDueEpochMillis"),
                        isActive = o.optBoolean("isActive", true),
                        notes = o.optString("notes", ""),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
            }
        }

        return BackupPayload(
            formatVersion = root.getInt("formatVersion"),
            createdAtMillis = root.getLong("createdAtMillis"),
            checksumSha256 = root.optString("checksumSha256", ""),
            preferences = prefs,
            categories = categories,
            transactions = transactions,
            budgets = budgets,
            goals = goals,
            recurring = recurring
        )
    }
}
