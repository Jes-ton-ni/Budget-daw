@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class
)

package com.seatech.mybudgettracker.presentation.transactions

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.seatech.mybudgettracker.domain.model.TransactionType
import com.seatech.mybudgettracker.presentation.components.CurrencyTextField
import com.seatech.mybudgettracker.presentation.theme.AppColors
import com.seatech.mybudgettracker.utils.DateUtils
import java.util.Calendar

@Composable
fun TransactionEditScreen(navController: NavController, viewModel: TransactionEditViewModel = hiltViewModel()) {
    val form by viewModel.form.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val methods by viewModel.paymentMethods.collectAsState()
    val funds by viewModel.funds.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val context = LocalContext.current

    var showCustomCategory by remember { mutableStateOf(false) }
    var customCategoryName by remember { mutableStateOf("") }
    var methodExpanded by remember { mutableStateOf(false) }
    var fundExpanded by remember { mutableStateOf(false) }

    val isExpense = form.type == TransactionType.EXPENSE
    val accent = if (isExpense) AppColors.Expense else AppColors.Income

    // Only categories belonging to the selected transaction type are offered.
    val visibleCategories = categories.filter { it.type == form.type }

    LaunchedEffect(Unit) {
        viewModel.saved.collect { navController.popBackStack() }
    }
    LaunchedEffect(form.type) {
        // Switching type clears the previously selected category; close the custom input too.
        showCustomCategory = false
        customCategoryName = ""
    }

    fun showDateDialog() {
        val calendar = Calendar.getInstance().apply { timeInMillis = form.date }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val updated = Calendar.getInstance().apply {
                    timeInMillis = form.date
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                }
                viewModel.setDate(updated.timeInMillis)
            },
            calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun showTimeDialog() {
        val calendar = Calendar.getInstance().apply { timeInMillis = form.date }
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                val updated = Calendar.getInstance().apply {
                    timeInMillis = form.date
                    set(Calendar.HOUR_OF_DAY, hourOfDay)
                    set(Calendar.MINUTE, minute)
                }
                viewModel.setDate(updated.timeInMillis)
            },
            calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false
        ).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (form.id == 0L) "New transaction" else "Edit transaction") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    form.error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(6.dp))
                    }
                    Button(
                        onClick = viewModel::save,
                        enabled = !form.saving,
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text(if (form.saving) "Saving..." else if (form.id == 0L) "Save transaction" else "Save changes")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Transaction type
            Text("Transaction type", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TypeButton(
                    label = "Expense",
                    selected = isExpense,
                    color = AppColors.Expense,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.setType(TransactionType.EXPENSE) }
                )
                TypeButton(
                    label = "Income",
                    selected = !isExpense,
                    color = AppColors.Income,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.setType(TransactionType.INCOME) }
                )
            }
            Spacer(Modifier.height(16.dp))

            // Amount and description
            FormCard {
                CurrencyTextField("Amount", form.amount, viewModel::setAmount, settings.currencyCode)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = form.description,
                    onValueChange = viewModel::setDescription,
                    label = { Text("Description") },
                    placeholder = { Text(if (isExpense) "e.g. Lunch at canteen" else "e.g. Salary") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(16.dp))

            // Category — wraps cleanly and always shows every category for this type
            FormCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Category", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${visibleCategories.size} available",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    visibleCategories.forEach { category ->
                        FilterChip(
                            selected = form.category == category.name,
                            onClick = { viewModel.setCategory(category.name) },
                            label = { Text(category.name) },
                            leadingIcon = if (form.category == category.name) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent.copy(alpha = 0.16f),
                                selectedLabelColor = accent,
                                selectedLeadingIconColor = accent
                            )
                        )
                    }
                    FilterChip(
                        selected = showCustomCategory,
                        onClick = {
                            showCustomCategory = !showCustomCategory
                            customCategoryName = ""
                        },
                        label = { Text("+ New category") }
                    )
                }
                if (form.category.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(accent))
                        Spacer(Modifier.width(8.dp))
                        Text("Selected: ${form.category}", style = MaterialTheme.typography.bodySmall, color = accent)
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { viewModel.setCategory("") }) { Text("Clear") }
                    }
                }
                if (showCustomCategory) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = customCategoryName,
                            onValueChange = { customCategoryName = it },
                            label = { Text("New ${if (isExpense) "expense" else "income"} category") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = {
                            viewModel.addCustomCategory(customCategoryName)
                            customCategoryName = ""
                            showCustomCategory = false
                        }) { Text("Add") }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            // Payment method, date and time
            FormCard {
                ExposedDropdownMenuBox(expanded = methodExpanded, onExpandedChange = { methodExpanded = it }) {
                    OutlinedTextField(
                        value = form.paymentMethod,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Payment method") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(methodExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = methodExpanded, onDismissRequest = { methodExpanded = false }) {
                        (methods.map { it.name } + "Other").distinct().forEach { method ->
                            DropdownMenuItem(
                                text = { Text(method) },
                                onClick = { viewModel.setPaymentMethod(method); methodExpanded = false }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                ExposedDropdownMenuBox(expanded = fundExpanded, onExpandedChange = { fundExpanded = it }) {
                    OutlinedTextField(
                        value = funds.firstOrNull { it.id == form.fundId }?.name ?: "Unassigned",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fund / account") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(fundExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = fundExpanded, onDismissRequest = { fundExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Unassigned") },
                            onClick = { viewModel.setFund(0L); fundExpanded = false }
                        )
                        funds.forEach { fund ->
                            DropdownMenuItem(
                                text = { Text(fund.name) },
                                onClick = { viewModel.setFund(fund.id); fundExpanded = false }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { showDateDialog() }, modifier = Modifier.weight(1f)) {
                        Text(DateUtils.formatDate(form.date))
                    }
                    Button(onClick = { showTimeDialog() }, modifier = Modifier.weight(1f)) {
                        Text(DateUtils.formatTime(form.date))
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = form.notes,
                    onValueChange = viewModel::setNotes,
                    label = { Text("Notes (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FormCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
private fun TypeButton(
    label: String,
    selected: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val background = if (selected) color.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface
    val border = if (selected) color else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    Card(
        modifier = modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = background),
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(Icons.Default.Check, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(label, color = if (selected) color else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
        }
    }
}
