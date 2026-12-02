@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.seatech.mybudgettracker.presentation.funds

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.seatech.mybudgettracker.domain.model.FundType
import com.seatech.mybudgettracker.presentation.components.ConfirmDialog
import com.seatech.mybudgettracker.presentation.components.CurrencyTextField
import com.seatech.mybudgettracker.presentation.components.EmptyState
import com.seatech.mybudgettracker.presentation.components.SectionTitle
import com.seatech.mybudgettracker.presentation.theme.AppColors
import com.seatech.mybudgettracker.utils.CurrencyFormatter

private val fundColors = listOf("#087F5B", "#16865B", "#2F6FB0", "#142B3A", "#E08A2E", "#8E5FC7")

private fun fundIcon(type: FundType): ImageVector = when (type) {
    FundType.CASH -> Icons.Default.Money
    FundType.E_WALLET -> Icons.Default.AccountBalanceWallet
    FundType.BANK -> Icons.Default.AccountBalance
    FundType.CARD -> Icons.Default.CreditCard
    FundType.OTHER -> Icons.Default.Wallet
}

private fun fundTypeLabel(type: FundType): String = when (type) {
    FundType.CASH -> "Cash"
    FundType.E_WALLET -> "E-wallet"
    FundType.BANK -> "Bank"
    FundType.CARD -> "Card"
    FundType.OTHER -> "Other"
}

@Composable
fun FundsScreen(viewModel: FundsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val message by viewModel.message.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf(0L) }
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(FundType.CASH) }
    var opening by remember { mutableStateOf("") }
    var color by remember { mutableStateOf(fundColors.first()) }
    var pendingArchiveId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(message) { if (message != null) viewModel.clearMessage() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Funds") }) },
        floatingActionButton = {
            androidx.compose.material3.FloatingActionButton(
                onClick = {
                    editingId = 0L
                    name = ""; opening = ""; type = FundType.CASH; color = fundColors.first()
                    showDialog = true
                },
                containerColor = AppColors.PesoWiseGreen,
                contentColor = Color.White
            ) { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Add fund") }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding).padding(16.dp)
        ) {
            val overview = state.overview
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(AppColors.PesoWiseGreen, Color(0xFF045C43))
                    ))
                    .padding(18.dp)
            ) {
                Column {
                    Text("TOTAL IN FUNDS", color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        CurrencyFormatter.format(overview?.totalBalanceCents ?: 0L, state.currencyCode),
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    Row {
                        Text("Income ${CurrencyFormatter.compact(overview?.totalIncomeCents ?: 0L, state.currencyCode)}", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                        Text("Expenses ${CurrencyFormatter.compact(overview?.totalExpenseCents ?: 0L, state.currencyCode)}", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            SectionTitle("Your funds (${overview?.funds?.size ?: 0})")
            if (overview?.funds.isNullOrEmpty()) {
                EmptyState("No funds yet. Tap + to add Cash, an e-wallet, or a bank account.")
            }
            overview?.funds?.forEach { item ->
                val tint = runCatching { Color(android.graphics.Color.parseColor(item.fund.colorHex)) }
                    .getOrDefault(AppColors.PesoWiseGreen)
                Card(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(40.dp).clip(CircleShape).background(tint.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(fundIcon(item.fund.type), contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.fund.name, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${fundTypeLabel(item.fund.type)} • ${item.transactionCount} transaction(s)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                editingId = item.fund.id
                                name = item.fund.name
                                type = item.fund.type
                                opening = CurrencyFormatter.format(item.fund.openingBalanceCents)
                                    .replace(CurrencyFormatter.symbol("PHP"), "").trim()
                                color = item.fund.colorHex
                                showDialog = true
                            }) { Icon(Icons.Default.Edit, contentDescription = "Edit fund", modifier = Modifier.size(18.dp)) }
                            IconButton(onClick = { pendingArchiveId = item.fund.id }) {
                                Icon(Icons.Default.Delete, contentDescription = "Archive fund", tint = AppColors.Expense, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            CurrencyFormatter.format(item.balanceCents, state.currencyCode),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (item.balanceCents < 0) AppColors.Expense else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Opening ${CurrencyFormatter.format(item.fund.openingBalanceCents, state.currencyCode)}  •  " +
                                "In ${CurrencyFormatter.compact(item.incomeCents, state.currencyCode)}  •  " +
                                "Out ${CurrencyFormatter.compact(item.expenseCents, state.currencyCode)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            val unassigned = overview?.unassigned
            if (unassigned != null && unassigned.transactionCount > 0) {
                Spacer(Modifier.height(12.dp))
                Card(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Unassigned transactions", fontWeight = FontWeight.SemiBold)
                        Text(
                            "${unassigned.transactionCount} record(s) • net ${CurrencyFormatter.format(unassigned.balanceCents, state.currencyCode)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Edit a transaction to assign it to a fund.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(80.dp))
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editingId == 0L) "New fund" else "Edit fund") },
            text = {
                Column {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Fund name") }, singleLine = true)
                    Spacer(Modifier.height(10.dp))
                    Text("Type", style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FundType.entries.forEach { option ->
                            FilterChip(
                                selected = type == option,
                                onClick = { type = option },
                                label = { Text(fundTypeLabel(option)) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    CurrencyTextField("Opening balance", opening, { opening = it }, state.currencyCode)
                    Spacer(Modifier.height(10.dp))
                    Text("Color", style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        fundColors.forEach { hex ->
                            Box(
                                Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(AppColors.PesoWiseGreen))
                                    .clickable { color = hex }
                                    .padding(if (color == hex) 4.dp else 0.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (color == hex) {
                                    Box(Modifier.size(12.dp).clip(CircleShape).background(Color.White))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveFund(name, type, opening, color, editingId)
                    showDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }

    pendingArchiveId?.let { id ->
        ConfirmDialog(
            title = "Archive fund?",
            message = "Transactions using this fund become unassigned. No transaction is deleted.",
            confirmLabel = "Archive",
            onConfirm = { viewModel.archiveFund(id) },
            onDismiss = { pendingArchiveId = null }
        )
    }
}
