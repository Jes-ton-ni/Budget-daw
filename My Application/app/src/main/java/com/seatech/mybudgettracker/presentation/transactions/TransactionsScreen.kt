@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class
)

package com.seatech.mybudgettracker.presentation.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.seatech.mybudgettracker.domain.model.TransactionType
import com.seatech.mybudgettracker.navigation.Routes
import com.seatech.mybudgettracker.presentation.components.AddFloatingButton
import com.seatech.mybudgettracker.presentation.components.ConfirmDialog
import com.seatech.mybudgettracker.presentation.components.EmptyState
import com.seatech.mybudgettracker.presentation.components.TransactionRow
import com.seatech.mybudgettracker.presentation.theme.AppColors
import com.seatech.mybudgettracker.utils.CurrencyFormatter
import com.seatech.mybudgettracker.utils.DateUtils

@Composable
fun TransactionsScreen(navController: NavController, viewModel: TransactionsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var showFilters by remember { mutableStateOf(false) }
    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var fundExpanded by remember { mutableStateOf(false) }
    var sortExpanded by remember { mutableStateOf(false) }

    val visibleCategories = when (state.filters.type) {
        TransactionType.INCOME -> state.categories.income
        TransactionType.EXPENSE -> state.categories.expense
        null -> state.categories.all
    }

    val activeFilterCount = (if (state.filters.range != "ALL") 1 else 0) +
        (if (state.filters.category != null) 1 else 0) +
        (if (state.filters.fundId != null) 1 else 0) +
        (if (state.filters.sort != "date") 1 else 0)

    val incomeTotal = state.transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents }
    val expenseTotal = state.transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents }

    val grouped = remember(state.transactions) {
        state.transactions.groupBy { DateUtils.dayKey(it.date) }.toList()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transactions") },
                actions = {
                    BadgedBox(
                        badge = {
                            if (activeFilterCount > 0) {
                                Badge { Text(activeFilterCount.toString()) }
                            }
                        }
                    ) {
                        IconButton(onClick = { showFilters = true }) {
                            Icon(Icons.Default.FilterList, contentDescription = "Filters")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            AddFloatingButton { navController.navigate(Routes.editTransaction(0L)) }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {

            // Compact, always-visible search field.
            OutlinedTextField(
                value = state.filters.search,
                onValueChange = viewModel::setSearch,
                label = { Text("Search transactions") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.filters.search.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearch("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // One slim row: type chips + filter entry point.
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = state.filters.type == null,
                    onClick = { viewModel.setType(null) },
                    label = { Text("All") }
                )
                Spacer(Modifier.size(6.dp))
                FilterChip(
                    selected = state.filters.type == TransactionType.INCOME,
                    onClick = { viewModel.setType(TransactionType.INCOME) },
                    label = { Text("Income") }
                )
                Spacer(Modifier.size(6.dp))
                FilterChip(
                    selected = state.filters.type == TransactionType.EXPENSE,
                    onClick = { viewModel.setType(TransactionType.EXPENSE) },
                    label = { Text("Expenses") }
                )
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { showFilters = true }) {
                    Text(if (activeFilterCount > 0) "Filters ($activeFilterCount)" else "Filters")
                }
            }

            // Single-line result summary instead of a tall card.
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${state.transactions.size} record${if (state.transactions.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "In ${CurrencyFormatter.compact(incomeTotal, state.currencyCode)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AppColors.Income
                )
                Spacer(Modifier.size(10.dp))
                Text(
                    "Out ${CurrencyFormatter.compact(expenseTotal, state.currencyCode)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AppColors.Expense
                )
            }
            HorizontalDivider(Modifier.fillMaxWidth())

            // The list gets nearly the whole screen.
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (grouped.isEmpty()) {
                    item { EmptyState("No transactions match these filters. Try changing the search or filters.") }
                }
                grouped.forEach { (dayKey, dayTransactions) ->
                    stickyHeader(key = "header_$dayKey") {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val todayKey = DateUtils.dayKey(System.currentTimeMillis())
                            val yesterdayKey = DateUtils.dayKey(System.currentTimeMillis() - 86_400_000L)
                            val label = when (dayKey) {
                                todayKey -> "Today"
                                yesterdayKey -> "Yesterday"
                                else -> DateUtils.formatDate(dayTransactions.first().date)
                            }
                            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(
                                CurrencyFormatter.format(
                                    dayTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents },
                                    state.currencyCode
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = AppColors.Expense
                            )
                        }
                    }
                    items(dayTransactions, key = { it.id }) { transaction ->
                        TransactionRow(
                            transaction = transaction,
                            currencyCode = state.currencyCode,
                            fundName = state.funds.firstOrNull { it.id == transaction.fundId }?.name,
                            onClick = { navController.navigate(Routes.editTransaction(transaction.id)) },
                            onDelete = { pendingDeleteId = transaction.id }
                        )
                    }
                }
            }
        }
    }

    if (showFilters) {
        ModalBottomSheet(onDismissRequest = { showFilters = false }) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("Filters", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))

                Text("Period", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("ALL" to "All time", "TODAY" to "Today", "WEEK" to "7 days", "MONTH" to "This month")
                        .forEach { (value, label) ->
                            FilterChip(
                                selected = state.filters.range == value,
                                onClick = { viewModel.setRange(value) },
                                label = { Text(label) }
                            )
                        }
                }
                Spacer(Modifier.height(16.dp))

                Text("Category", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = it }) {
                    OutlinedTextField(
                        value = state.filters.category ?: "All categories",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("All categories") },
                            onClick = { viewModel.setCategory(null); categoryExpanded = false }
                        )
                        visibleCategories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category) },
                                onClick = { viewModel.setCategory(category); categoryExpanded = false }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))

                Text("Fund", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                ExposedDropdownMenuBox(expanded = fundExpanded, onExpandedChange = { fundExpanded = it }) {
                    OutlinedTextField(
                        value = state.funds.firstOrNull { it.id == state.filters.fundId }?.name
                            ?: if (state.filters.fundId == 0L) "Unassigned" else "All funds",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = fundExpanded, onDismissRequest = { fundExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("All funds") },
                            onClick = { viewModel.setFund(null); fundExpanded = false }
                        )
                        state.funds.forEach { fund ->
                            DropdownMenuItem(
                                text = { Text(fund.name) },
                                onClick = { viewModel.setFund(fund.id); fundExpanded = false }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Unassigned") },
                            onClick = { viewModel.setFund(0L); fundExpanded = false }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))

                Text("Sort by", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                ExposedDropdownMenuBox(expanded = sortExpanded, onExpandedChange = { sortExpanded = it }) {
                    OutlinedTextField(
                        value = when (state.filters.sort) {
                            "amount" -> "Highest amount"
                            "dateOldest" -> "Oldest first"
                            else -> "Newest first"
                        },
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                        listOf("date" to "Newest first", "dateOldest" to "Oldest first", "amount" to "Highest amount")
                            .forEach { (value, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = { viewModel.setSort(value); sortExpanded = false }
                                )
                            }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth()) {
                    TextButton(onClick = { viewModel.clearFilters() }, modifier = Modifier.weight(1f)) {
                        Text("Clear all")
                    }
                    Button(onClick = { showFilters = false }, modifier = Modifier.weight(1f)) {
                        Text("Done")
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    pendingDeleteId?.let { id ->
        ConfirmDialog(
            title = "Delete transaction?",
            message = "This record will be removed from all reports and calculations. This cannot be undone.",
            onConfirm = { viewModel.delete(id) },
            onDismiss = { pendingDeleteId = null }
        )
    }
}
