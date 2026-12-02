package com.seatech.mybudgettracker.security

import android.content.Context
import android.content.Intent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.seatech.mybudgettracker.R

object BiometricAuth {

    private const val AUTHENTICATORS =
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL

    fun status(context: Context): Int = BiometricManager.from(context).canAuthenticate(AUTHENTICATORS)

    fun isReady(context: Context): Boolean =
        status(context) == BiometricManager.BIOMETRIC_SUCCESS

    fun enrollIntent(): Intent = Intent(android.provider.Settings.ACTION_BIOMETRIC_ENROLL).apply {
        putExtra(
            android.provider.Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED,
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )
    }

    fun showPrompt(
        activity: FragmentActivity,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onCancel: () -> Unit,
        onNotConfigured: () -> Unit
    ) {
        if (!isReady(activity)) {
            onNotConfigured()
            return
        }
        val executor = ContextCompat.getMainExecutor(activity)
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                when (errorCode) {
                    BiometricPrompt.ERROR_USER_CANCELED,
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                    BiometricPrompt.ERROR_CANCELED -> onCancel()
                    BiometricPrompt.ERROR_NO_BIOMETRICS,
                    BiometricPrompt.ERROR_NO_DEVICE_CREDENTIAL,
                    BiometricPrompt.ERROR_HW_NOT_PRESENT -> onNotConfigured()
                    BiometricPrompt.ERROR_LOCKOUT -> onError("Too many attempts. Try again later or use your device PIN.")
                    BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> onError("Biometrics are locked. Unlock with your device PIN, then reopen the app.")
                    else -> onError(errString.toString())
                }
            }

            override fun onAuthenticationFailed() {
                onError("Authentication failed. Please try again.")
            }
        }
        val prompt = BiometricPrompt(activity, executor, callback)
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(activity.getString(R.string.biometric_title))
            .setSubtitle(activity.getString(R.string.biometric_subtitle))
            .setAllowedAuthenticators(AUTHENTICATORS)
            .setConfirmationRequired(false)
            .build()
        prompt.authenticate(info)
    }
}
