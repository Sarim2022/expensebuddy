package com.example.moneybud.userdetails

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneybud.R
import com.example.moneybud.data.AppRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed class AvatarPick {
    data class Preset(val resId: Int) : AvatarPick()
    data class Gallery(val uri: Uri?) : AvatarPick()
}

class UserDetailsViewModel : ViewModel() {

    var name by mutableStateOf("")
        private set
    var walletName by mutableStateOf("")
        private set

    /** Digit-only string; empty means no balance entered. */
    private var balanceDigitString by mutableStateOf("")

    /** Raw digit text for the balance field (no commas); use with [ThousandsSeparatorVisualTransformation]. */
    val balanceDigitText: String get() = balanceDigitString

    val balanceRaw: Long?
        get() = balanceDigitString.toLongOrNull()

    val formattedBalance: String
        get() = formatDigitsWithCommasPrivate(balanceDigitString)

    var mainAvatarPick by mutableStateOf<AvatarPick?>(null)
        private set

    var showAvatarSheet by mutableStateOf(false)
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    private var nameTouched by mutableStateOf(false)
    private var walletTouched by mutableStateOf(false)
    private var balanceTouched by mutableStateOf(false)

    val balanceOverLimit: Boolean
        get() = (balanceRaw ?: 0L) > MAX_BALANCE

    val nameShowError: Boolean get() = nameTouched && name.isBlank()
    val walletShowError: Boolean get() = walletTouched && walletName.isBlank()
    val balanceEmptyError: Boolean get() = balanceTouched && balanceDigitString.isEmpty()

    val balanceLimitMessage: String?
        get() = if (balanceOverLimit) "Out of limit" else null

    val isNextEnabled: Boolean
        get() = name.isNotBlank() &&
            walletName.isNotBlank() &&
            balanceDigitString.isNotBlank() &&
            !balanceOverLimit &&
            !isSubmitting

    /** Alias for UI binding (same as [isNextEnabled]). */
    val buttonEnabled: Boolean get() = isNextEnabled

    fun updateName(value: String) {
        name = value
    }

    fun updateWalletName(value: String) {
        walletName = value
    }

    fun updateBalanceDigits(input: String) {
        balanceDigitString = normalizeBalanceDigitsPrivate(input.filter { it.isDigit() })
    }

    fun onNameFocusChange(focused: Boolean) {
        if (!focused) nameTouched = true
    }

    fun onWalletFocusChange(focused: Boolean) {
        if (!focused) walletTouched = true
    }

    fun onBalanceFocusChange(focused: Boolean) {
        if (!focused) balanceTouched = true
    }

    fun openAvatarSheet() {
        showAvatarSheet = true
    }

    fun dismissAvatarSheet() {
        showAvatarSheet = false
    }

    fun setAvatarPick(pick: AvatarPick) {
        mainAvatarPick = pick
    }

    fun submit(onComplete: () -> Unit) {
        if (!isNextEnabled || isSubmitting) return
        viewModelScope.launch {
            isSubmitting = true
            delay(1_000)
            val balance = balanceRaw?.toDouble() ?: 0.0
            when (val pick = mainAvatarPick) {
                is AvatarPick.Preset ->
                    AppRepository.completeOnboarding(
                        name = name,
                        walletName = walletName,
                        startingBalance = balance,
                        avatarPresetResId = pick.resId,
                        avatarGalleryUri = null
                    )
                is AvatarPick.Gallery ->
                    AppRepository.completeOnboarding(
                        name = name,
                        walletName = walletName,
                        startingBalance = balance,
                        avatarPresetResId = R.drawable.camera,
                        avatarGalleryUri = pick.uri?.toString()
                    )
                null ->
                    AppRepository.completeOnboarding(
                        name = name,
                        walletName = walletName,
                        startingBalance = balance,
                        avatarPresetResId = R.drawable.camera,
                        avatarGalleryUri = null
                    )
            }
            isSubmitting = false
            onComplete()
        }
    }

    private fun normalizeBalanceDigitsPrivate(digits: String): String {
        if (digits.isEmpty()) return ""
        val trimmed = digits.trimStart('0')
        return if (trimmed.isEmpty()) "0" else trimmed
    }

    private fun formatDigitsWithCommasPrivate(digits: String): String {
        if (digits.isEmpty()) return ""
        val rev = digits.reversed()
        return rev.chunked(3).joinToString(",").reversed()
    }

    companion object {
        const val MAX_BALANCE = 1_000_000L
    }
}
