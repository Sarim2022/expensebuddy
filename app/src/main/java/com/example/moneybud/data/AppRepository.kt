package com.example.moneybud.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.moneybud.R
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

/**
 * App state with SharedPreferences persistence for onboarding, profile, transactions, and settings.
 */
object AppRepository {
    var isOnboarded: Boolean by mutableStateOf(false)
        private set

    var profile: UserProfile by mutableStateOf(UserProfile())
        private set

    var notificationsEnabled: Boolean by mutableStateOf(true)
        private set

    val transactions = mutableStateListOf<Transaction>()

    private var prefs: SharedPreferences? = null
    private lateinit var applicationContext: Context

    fun init(context: Context) {
        if (prefs != null && ::applicationContext.isInitialized) return
        applicationContext = context.applicationContext
        prefs = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        loadFromDisk()
    }

    private fun sp(): SharedPreferences = prefs ?: error("AppRepository.init must be called before use")

    private fun loadFromDisk() {
        val p = sp()
        isOnboarded = p.getBoolean(KEY_ONBOARDED, false)
        notificationsEnabled = p.getBoolean(KEY_NOTIF, true)
        if (isOnboarded) {
            profile = UserProfile(
                displayName = p.getString(KEY_NAME, "").orEmpty(),
                walletName = p.getString(KEY_WALLET, "").orEmpty(),
                startingBalance = p.getString(KEY_BALANCE, "0")?.toDoubleOrNull() ?: 0.0,
                avatarPresetResId = p.getInt(KEY_AVATAR_PRESET, R.drawable.camera),
                avatarGalleryUri = p.getString(KEY_AVATAR_URI, null)?.takeIf { it.isNotBlank() }
            )
        } else {
            profile = UserProfile()
        }
        transactions.clear()
        parseTransactions(p.getString(KEY_TRANSACTIONS, "[]").orEmpty())
    }

    private fun parseTransactions(json: String) {
        try {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                transactions.add(
                    Transaction(
                        id = o.getString("id"),
                        title = o.getString("title"),
                        amount = o.getDouble("amount"),
                        category = FinanceCategory.valueOf(o.getString("category")),
                        contact = o.optString("contact", ""),
                        notes = o.optString("notes", ""),
                        dateMillis = o.getLong("dateMillis"),
                        reminderEnabled = o.optBoolean("reminderEnabled", false),
                        dueDateMillis = if (o.has("dueDateMillis")) o.optLong("dueDateMillis", 0L) else 0L,
                        notificationId = o.optInt("notificationId", 0)
                    )
                )
            }
        } catch (_: Exception) {
            // ignore corrupt storage
        }
    }

    private fun persistProfileAndFlag() {
        val p = sp().edit()
            .putBoolean(KEY_ONBOARDED, isOnboarded)
            .putString(KEY_NAME, profile.displayName)
            .putString(KEY_WALLET, profile.walletName)
            .putString(KEY_BALANCE, profile.startingBalance.toString())
            .putInt(KEY_AVATAR_PRESET, profile.avatarPresetResId)
        if (profile.avatarGalleryUri != null) {
            p.putString(KEY_AVATAR_URI, profile.avatarGalleryUri)
        } else {
            p.remove(KEY_AVATAR_URI)
        }
        p.apply()
    }

    private fun persistTransactions() {
        val arr = JSONArray()
        for (t in transactions) {
            val o = JSONObject()
            o.put("id", t.id)
            o.put("title", t.title)
            o.put("amount", t.amount)
            o.put("category", t.category.name)
            o.put("contact", t.contact)
            o.put("notes", t.notes)
            o.put("dateMillis", t.dateMillis)
            o.put("reminderEnabled", t.reminderEnabled)
            o.put("dueDateMillis", t.dueDateMillis)
            o.put("notificationId", t.notificationId)
            arr.put(o)
        }
        sp().edit().putString(KEY_TRANSACTIONS, arr.toString()).apply()
    }

    private fun persistNotifications() {
        sp().edit().putBoolean(KEY_NOTIF, notificationsEnabled).apply()
    }

    fun completeOnboarding(
        name: String,
        walletName: String,
        startingBalance: Double,
        avatarPresetResId: Int,
        avatarGalleryUri: String?
    ) {
        profile = UserProfile(
            displayName = name.trim(),
            walletName = walletName.trim(),
            startingBalance = startingBalance,
            avatarPresetResId = avatarPresetResId,
            avatarGalleryUri = avatarGalleryUri
        )
        isOnboarded = true
        persistProfileAndFlag()
        persistTransactions()
    }

    fun updateNotificationsEnabled(enabled: Boolean) {
        notificationsEnabled = enabled
        persistNotifications()
    }

    fun addTransaction(
        title: String,
        amount: Double,
        category: FinanceCategory,
        contact: String,
        notes: String,
        dateMillis: Long
    ) {
        val tx = Transaction(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            amount = amount,
            category = category,
            contact = contact.trim(),
            notes = notes.trim(),
            dateMillis = dateMillis,
            reminderEnabled = false,
            dueDateMillis = 0L,
            notificationId = 0
        )
        transactions.add(0, tx)
        persistTransactions()
    }

    fun updateTransaction(updated: Transaction) {
        val idx = transactions.indexOfFirst { it.id == updated.id }
        if (idx < 0) return
        transactions[idx] = updated
        persistTransactions()
    }

    fun deleteTransaction(transactionId: String) {
        transactions.removeAll { it.id == transactionId }
        persistTransactions()
    }

    fun logout() {
        isOnboarded = false
        profile = UserProfile()
        notificationsEnabled = true
        transactions.clear()
        sp().edit().clear().apply()
    }

    fun sumFor(category: FinanceCategory): Double =
        transactions.filter { it.category == category }.sumOf { it.amount }

    fun netFromTransactions(): Double {
        val income = sumFor(FinanceCategory.Income)
        val expense = sumFor(FinanceCategory.Expense)
        return income - expense
    }

    fun todayTransactionCount(): Int {
        val today = Calendar.getInstance()
        val day = today.get(Calendar.DAY_OF_YEAR)
        val year = today.get(Calendar.YEAR)
        return transactions.count {
            val cal = Calendar.getInstance().apply { timeInMillis = it.dateMillis }
            cal.get(Calendar.DAY_OF_YEAR) == day && cal.get(Calendar.YEAR) == year
        }
    }

    fun totalBalance(): Double = profile.startingBalance + netFromTransactions()

    private const val PREFS_NAME = "moneybud_prefs"
    private const val KEY_ONBOARDED = "onboarded"
    private const val KEY_NAME = "profile_name"
    private const val KEY_WALLET = "profile_wallet"
    private const val KEY_BALANCE = "profile_balance"
    private const val KEY_AVATAR_PRESET = "profile_avatar_preset"
    private const val KEY_AVATAR_URI = "profile_avatar_uri"
    private const val KEY_TRANSACTIONS = "transactions_json"
    private const val KEY_NOTIF = "notifications_enabled"
}
