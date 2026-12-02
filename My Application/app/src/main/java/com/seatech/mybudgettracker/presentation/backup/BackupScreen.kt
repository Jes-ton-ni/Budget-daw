package com.seatech.mybudgettracker.presentation.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.seatech.mybudgettracker.presentation.components.ConfirmDialog
import com.seatech.mybudgettracker.presentation.components.SectionTitle
import com.seatech.mybudgettracker.utils.DateUtils

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(navController: NavController, viewModel: BackupViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val transactions by viewModel.transactions.collectAsState()

    val createCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) viewModel.exportCsv(uri, transactions)
    }
    val createReport = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) viewModel.exportReport(uri, transactions, DateUtils.monthName(
            DateUtils.yearMonthOf(System.currentTimeMillis()).year,
            DateUtils.yearMonthOf(System.currentTimeMillis()).monthValue
        ))
    }
    val createJson = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) viewModel.exportBackup(uri)
    }
    val openBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.readBackup(uri)
    }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Backup & restore") },
            navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } }
        )
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Card(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp)) {
                    SectionTitle("Export")
                    Text("Save files to your device using the Android file picker.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { createCsv.launch("budget-transactions.csv") }, Modifier.fillMaxWidth()) { Text("Export transactions (CSV)") }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { createReport.launch("budget-report.csv") }, Modifier.fillMaxWidth()) { Text("Export financial report (CSV)") }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { createJson.launch("my-budget-backup.json") }, Modifier.fillMaxWidth()) { Text("Backup whole database (JSON)") }
                }
            }
            Spacer(Modifier.height(12.dp))
            Card(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp)) {
                    SectionTitle("Restore")
                    Text("Backups are validated before import. Records are ADDED with new IDs; existing data is never overwritten.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { openBackup.launch(arrayOf("application/json", "text/*")) }, Modifier.fillMaxWidth()) { Text("Choose backup file") }
                    state.preview?.let { preview ->
                        Spacer(Modifier.height(12.dp))
                        Text("Preview", fontWeight = FontWeight.Bold)
                        Text("Transactions: ${preview.transactions.size}")
                        Text("Monthly budgets: ${preview.monthlyBudgets.size}")
                        Text("Category budgets: ${preview.categoryBudgets.size}")
                        Text("Savings goals: ${preview.goals.size}")
                        Text("Goal allocations: ${preview.allocations.size}")
                        Text("Funds: ${preview.funds.size}")
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = { viewModel.confirmRestore() }, Modifier.fillMaxWidth(), enabled = !state.busy) { Text("Confirm restore") }
                    }
                }
            }
            state.message?.let {
                Spacer(Modifier.height(14.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(80.dp))
        }
    }

}
