package com.seatech.mybudgettracker.presentation.auth

import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.seatech.mybudgettracker.R
import com.seatech.mybudgettracker.presentation.theme.AppColors
import com.seatech.mybudgettracker.security.BiometricAuth

private fun Context.findFragmentActivity(): FragmentActivity? {
    var current = this
    while (current is ContextWrapper) {
        if (current is FragmentActivity) return current
        current = current.baseContext
    }
    return null
}

@Composable
fun AuthScreen(viewModel: AuthViewModel) {
    val context = LocalContext.current
    val ready = remember { mutableStateOf(BiometricAuth.isReady(context)) }
    val message = remember { mutableStateOf<String?>(null) }

    fun authenticate() {
        val activity = context.findFragmentActivity()
        if (activity == null) {
            message.value = "Unable to open authentication. Please restart the app."
            return
        }
        BiometricAuth.showPrompt(
            activity = activity,
            onSuccess = { message.value = null; viewModel.unlock() },
            onError = { message.value = it },
            onCancel = { message.value = "Authentication cancelled. Unlock to continue." },
            onNotConfigured = { message.value = "No biometric or device credential is configured on this phone." }
        )
    }

    LaunchedEffect(Unit) {
        ready.value = BiometricAuth.isReady(context)
        if (ready.value) authenticate()
    }

    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(AppColors.PesoWiseGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_pesowise_logo),
                contentDescription = stringResource(R.string.app_name),
                tint = Color.Unspecified,
                modifier = Modifier.size(60.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, color = AppColors.PesoWiseGreen)
        Text(stringResource(R.string.app_tagline), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Text("App locked", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Your financial records are protected. Authenticate to continue.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        if (message.value != null) {
            Text(message.value!!, color = AppColors.Expense, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
        }
        Button(onClick = { authenticate() }, modifier = Modifier.height(48.dp)) {
            Text("Unlock")
        }
        if (!ready.value) {
            Spacer(Modifier.height(16.dp))
            Text(
                "No fingerprint, face, or device PIN is set up. Open Android Security settings to add one, then return here.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = { context.startActivity(BiometricAuth.enrollIntent()) }) {
                Text("Open security settings")
            }
        }
    }
}
