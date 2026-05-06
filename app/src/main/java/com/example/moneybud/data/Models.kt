package com.example.moneybud.data

import com.example.moneybud.R

enum class FinanceCategory {
    Expense,
    Income,
    Lend,
    Borrowed,
    ManualTask
}

data class UserProfile(
    val displayName: String = "",
    val walletName: String = "",
    val startingBalance: Double = 0.0,
    /** Built-in drawable when user has not picked from gallery */
    val avatarPresetResId: Int = R.drawable.camera,
    /** `content://` URI string when user picks from gallery; takes precedence over preset when non-null */
    val avatarGalleryUri: String? = null
)

data class Transaction(
    val id: String,
    val title: String,
    val amount: Double,
    val category: FinanceCategory,
    val contact: String,
    val notes: String,
    val dateMillis: Long,
    /** When true and category is Lend/Borrowed, [dueDateMillis] triggers a local notification. */
    val reminderEnabled: Boolean = false,
    /** Combined local date+time for the reminder; meaningful when [reminderEnabled]. */
    val dueDateMillis: Long = 0L,
    /** Stable id for AlarmManager PendingIntent and NotificationManager.notify. */
    val notificationId: Int = 0
)
