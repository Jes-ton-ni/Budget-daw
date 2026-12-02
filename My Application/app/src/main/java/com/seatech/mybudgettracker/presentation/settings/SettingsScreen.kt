@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.seatech.mybudgettracker.presentation.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.seatech.mybudgettracker.navigation.Routes
import com.seatech.mybudgettracker.presentation.components.CurrencyTextField
import com.seatech.mybudgettracker.presentation.components.SectionTitle
import com.seatech.mybudgettracker.utils.CurrencyFormatter

@Composable
fun SettingsScreen(
    navController: NavController,
    onLockNow: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsState()
    val message by viewModel.message.collectAsState()
    var openingBalance by remember { mutableStateOf("") }

    LaunchedEffect(settings.openingBalanceCents) {
        openingBalance = if (settings.openingBalanceCents != 0L)
            CurrencyFormatter.format(settings.openingBalanceCents).replace(CurrencyFormatter.symbol("PHP"), "").trim()
        else ""
    }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setNotifications(granted)
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        Card(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp)) {
                SectionTitle("Security")
                SettingSwitch(
                    title = "App lock (biometrics / device PIN)",
                    subtitle = if (viewModel.biometricReady) "Fingerprint, face or device credential" else "Set up a screen lock or biometric in Android Settings first",
                    checked = settings.biometricEnabled,
                    enabled = viewModel.biometricReady || settings.biometricEnabled,
                    onCheckedChange = { viewModel.setBiometricEnabled(it) }
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onLockNow) { Text("Lock app now") }
            }
        }
        Spacer(Modifier.height(12.dp))

        Card(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp)) {
                SectionTitle("Appearance")
                Text("Theme", style = MaterialTheme.typography.bodyMedium)
                Column(Modifier.selectableGroup()) {
                    listOf("LIGHT" to "Light", "DARK" to "Dark", "SYSTEM" to "System default").forEach { (value, label) ->
                        Row(
                            Modifier.fillMaxWidth().height(44.dp).selectable(
                                selected = settings.themeMode == value,
                                onClick = { viewModel.setTheme(value) }
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = settings.themeMode == value, onClick = { viewModel.setTheme(value) })
                            Text(label)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        Card(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp)) {
                SectionTitle("Currency")
                Text("Display currency: ${settings.currencyCode} (${CurrencyFormatter.symbol(settings.currencyCode)})", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Row {
                    listOf("PHP", "USD", "EUR", "JPY").forEach { code ->
                        androidx.compose.material3.FilterChip(
                            selected = settings.currencyCode == code,
                            onClick = { viewModel.setCurrency(code) },
                            label = { Text(code) },
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                CurrencyTextField("Opening balance", openingBalance, { openingBalance = it }, settings.currencyCode)
                TextButton(onClick = { viewModel.setOpeningBalance(openingBalance) }) { Text("Save opening balance") }
            }
        }
        Spacer(Modifier.height(12.dp))

        Card(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp)) {
                SectionTitle("Notifications")
                SettingSwitch(
                    title = "Local notifications",
                    subtitle = "Daily summary, budget warnings and goal progress",
                    checked = settings.notificationsEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.setNotifications(enabled)
                        }
                    }
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        Card(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp)) {
                SectionTitle("Data")
                Text("Export transactions, reports and a full backup. Restore never overwrites existing records.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Button(onClick = { navController.navigate(Routes.BACKUP) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Backup & restore")
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        Card(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp)) {
                SectionTitle("About")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(com.seatech.mybudgettracker.R.drawable.ic_pesowise_logo),
                        contentDescription = null,
                        tint = androidx.compose.ui.graphics.Color.Unspecified,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("PesoWise v1.0.0", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("Every Peso. Every Purpose.", style = MaterialTheme.typography.bodySmall, color = AppColorsForSettings)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Offline-first personal finance manager. All data stays on this device.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        message?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = AppColorsForSettings, style = MaterialTheme.typography.bodySmall)
            LaunchedEffect(it) { viewModel.clearMessage() }
        }
        Spacer(Modifier.height(80.dp))
    }
}

private val AppColorsForSettings = androidx.compose.ui.graphics.Color(0xFF16865B)

@Composable
private fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, enabled = enabled, onCheckedChange = onCheckedChange)
    }
}
