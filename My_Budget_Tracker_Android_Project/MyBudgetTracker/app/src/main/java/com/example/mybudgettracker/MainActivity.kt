package com.example.mybudgettracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import com.example.mybudgettracker.data.*
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Navy = Color(0xFF142B3A)
private val Green = Color(0xFF16865B)
private val PaleGreen = Color(0xFFE5F4EC)
private val Red = Color(0xFFCB554D)
private val Muted = Color(0xFF6C7A82)
private val currency = NumberFormat.getCurrencyInstance(Locale("en", "PH")).apply {
    maximumFractionDigits = 2
}
private fun money(cents: Long) = currency.format(cents / 100.0)
private fun monthKey(time: Long): String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date(time))
private fun monthLabel(time: Long): String = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(time))
private fun dayLabel(time: Long): String = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(time))

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Green, secondary = Navy)) { BudgetTrackerApp(this@MainActivity) } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BudgetTrackerApp(activity: FragmentActivity) {
    val context = activity
    val dao = remember { BudgetDatabase.get(context).budgetDao() }
    val transactions by dao.observeTransactions().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var unlocked by remember { mutableStateOf(false) }
    var authMessage by remember { mutableStateOf("Unlock your budget") }
    var tab by remember { mutableStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    var showBudget by remember { mutableStateOf(false) }
    var budgetCents by remember { mutableLongStateOf(0L) }
    var budgetInput by remember { mutableStateOf("") }
    var selectedMonth by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(selectedMonth) {
        budgetCents = dao.getBudget(monthKey(selectedMonth))?.amountCents ?: 0L
        budgetInput = if (budgetCents > 0) "%.2f".format(Locale.US, budgetCents / 100.0) else ""
    }

    fun authenticate() {
        val manager = BiometricManager.from(context)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        if (manager.canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
            authMessage = "Set up a fingerprint or face unlock (or a secure screen lock) in Android Settings, then try again."
            return
        }
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    unlocked = true
                }
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    authMessage = errString.toString()
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("My Budget Tracker")
            .setSubtitle("Authenticate to view your financial records")
            .setAllowedAuthenticators(authenticators)
            .build()
        prompt.authenticate(info)
    }

    LaunchedEffect(Unit) { authenticate() }

    val now = Calendar.getInstance()
    val start = Calendar.getInstance().apply {
        timeInMillis = selectedMonth
        set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val end = Calendar.getInstance().apply { timeInMillis = start; add(Calendar.MONTH, 1) }.timeInMillis
    val monthTransactions = transactions.filter { it.dateMillis >= start && it.dateMillis < end }
    val income = monthTransactions.filter { it.type == "INCOME" }.sumOf { it.amountCents }
    val expenses = monthTransactions.filter { it.type == "EXPENSE" }.sumOf { it.amountCents }
    val savings = income - expenses
    val totalBalance = transactions.filter { it.type == "INCOME" }.sumOf { it.amountCents } -
            transactions.filter { it.type == "EXPENSE" }.sumOf { it.amountCents }
    val todayStart = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val todayExpenses = transactions.filter { it.type == "EXPENSE" && it.dateMillis >= todayStart }
        .sumOf { it.amountCents }

    if (!unlocked) {
        Surface(Modifier.fillMaxSize(), color = Navy) {
            Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Icon(Icons.Default.AccountBalanceWallet, null, tint = Color.White, modifier = Modifier.size(76.dp))
                Spacer(Modifier.height(20.dp))
                Text("My Budget Tracker", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(authMessage, color = Color.White.copy(alpha = .8f))
                Spacer(Modifier.height(24.dp))
                Button(onClick = { authenticate() }) { Text("Unlock with biometrics") }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Column { Text("My Budget Tracker", fontWeight = FontWeight.Bold); Text(monthLabel(selectedMonth), fontSize = 12.sp, color = Muted) } },
                actions = {
                    IconButton(onClick = { selectedMonth = Calendar.getInstance().apply { timeInMillis = selectedMonth; add(Calendar.MONTH, -1) }.timeInMillis }) {
                        Icon(Icons.Default.ChevronLeft, "Previous month")
                    }
                    IconButton(onClick = { selectedMonth = System.currentTimeMillis() }) { Icon(Icons.Default.Today, "Current month") }
                    IconButton(onClick = { selectedMonth = Calendar.getInstance().apply { timeInMillis = selectedMonth; add(Calendar.MONTH, 1) }.timeInMillis }) {
                        Icon(Icons.Default.ChevronRight, "Next month")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                listOf("Home", "Activity", "Budget", "Reports").forEachIndexed { index, label ->
                    NavigationBarItem(selected = tab == index, onClick = { tab = index },
                        icon = { Icon(listOf(Icons.Default.Home, Icons.Default.ReceiptLong, Icons.Default.Flag, Icons.Default.BarChart)[index], null) },
                        label = { Text(label) })
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, containerColor = Green, contentColor = Color.White) {
                Icon(Icons.Default.Add, "Add transaction")
            }
        }
    ) { padding ->
        when (tab) {
            0 -> DashboardScreen(Modifier.padding(padding), totalBalance, income, expenses, savings, budgetCents,
                todayExpenses, monthTransactions, onAdd = { showAdd = true }, onBudget = { showBudget = true })
            1 -> ActivityScreen(Modifier.padding(padding), monthTransactions, onDelete = { id -> scope.launch { dao.deleteTransaction(id) } })
            2 -> BudgetScreen(Modifier.padding(padding), budgetCents, expenses, onEdit = { showBudget = true })
            else -> ReportsScreen(Modifier.padding(padding), monthTransactions, income, expenses, savings)
        }
    }

    if (showAdd) AddTransactionDialog(
        onDismiss = { showAdd = false },
        onSave = { title, amount, type, category, method, note ->
            scope.launch {
                dao.insertTransaction(TransactionEntity(
                    title = title, amountCents = (amount.toDoubleOrNull()!! * 100).toLong(),
                    type = type, category = category, dateMillis = System.currentTimeMillis(),
                    paymentMethod = method, note = note
                ))
            }
            showAdd = false
        }
    )
    if (showBudget) {
        AlertDialog(
            onDismissRequest = { showBudget = false },
            title = { Text("Set monthly budget") },
            text = {
                Column {
                    Text("Enter your total spending limit for ${monthLabel(selectedMonth)}.")
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = budgetInput, onValueChange = { budgetInput = it },
                        label = { Text("Budget in PHP") }, prefix = { Text("₱") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = budgetInput.toDoubleOrNull()
                    if (value != null && value >= 0) scope.launch {
                        dao.saveBudget(MonthlyBudgetEntity(monthKey(selectedMonth), (value * 100).toLong()))
                        budgetCents = (value * 100).toLong()
                        showBudget = false
                    }
                }) { Text("Save budget") }
            },
            dismissButton = { TextButton(onClick = { showBudget = false }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardScreen(
    modifier: Modifier, balance: Long, income: Long, expenses: Long, savings: Long,
    budget: Long, today: Long, tx: List<TransactionEntity>, onAdd: () -> Unit, onBudget: () -> Unit
) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 16.dp), contentPadding = PaddingValues(bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("Total balance", color = Color.White.copy(alpha = .75f))
                    Text(money(balance), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MetricMini("Income", money(income), Color(0xFF8FE0B4))
                        MetricMini("Expenses", money(expenses), Color(0xFFFFB1A8))
                        MetricMini("Savings", money(savings), Color(0xFFB9D8FF))
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SmallMetricCard("Today's spending", money(today), Icons.Default.Today, Modifier.weight(1f))
                SmallMetricCard("Monthly budget", if (budget > 0) money((budget - expenses).coerceAtLeast(0)) else "Not set",
                    Icons.Default.Flag, Modifier.weight(1f))
            }
        }
        item {
            Card {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Budget progress", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = onBudget) { Text("Set budget") }
                    }
                    if (budget <= 0) Text("Set a monthly budget to track your spending limit.", color = Muted)
                    else {
                        val progress = (expenses.toFloat() / budget).coerceIn(0f, 1f)
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(10.dp))
                        Spacer(Modifier.height(6.dp))
                        Text("${(progress * 100).toInt()}% used  ·  ${money((budget - expenses).coerceAtLeast(0))} remaining",
                            color = if (expenses > budget) Red else Muted, fontSize = 13.sp)
                        if (expenses > budget) Text("You are over budget by ${money(expenses - budget)}", color = Red)
                    }
                }
            }
        }
        item {
            Card {
                Column(Modifier.padding(16.dp)) {
                    Text("Income vs expenses", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    BarComparison(income, expenses)
                }
            }
        }
        item { Text("Recent transactions", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
        if (tx.isEmpty()) item { EmptyState("No transactions this month", "Tap + to add your first income or expense.") }
        items(tx.take(5), key = { it.id }) { TransactionRow(it) }
        item {
            OutlinedButton(onClick = onAdd, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Add transaction")
            }
        }
    }
}

@Composable
private fun MetricMini(label: String, value: String, tint: Color) {
    Column {
        Text(label, color = Color.White.copy(alpha = .7f), fontSize = 12.sp)
        Text(value, color = tint, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
private fun SmallMetricCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Card(modifier) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, null, tint = Green)
            Spacer(Modifier.height(8.dp))
            Text(title, fontSize = 12.sp, color = Muted)
            Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
private fun ActivityScreen(modifier: Modifier, tx: List<TransactionEntity>, onDelete: (Long) -> Unit) {
    if (tx.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { EmptyState("No transactions yet", "Your recorded purchases and income will appear here.") }
    } else {
        LazyColumn(modifier.fillMaxSize().padding(horizontal = 16.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
            items(tx, key = { it.id }) { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { TransactionRow(item) }
                    IconButton(onClick = { onDelete(item.id) }) { Icon(Icons.Default.DeleteOutline, "Delete transaction", tint = Red) }
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun BudgetScreen(modifier: Modifier, budget: Long, expenses: Long, onEdit: () -> Unit) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Monthly spending plan", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Card {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text("Your spending limit", color = Muted)
                Text(if (budget > 0) money(budget) else "Not set", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                Text("Spent so far: ${money(expenses)}")
                if (budget > 0) {
                    LinearProgressIndicator(progress = { (expenses.toFloat() / budget).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(12.dp))
                    Text(if (expenses > budget) "Over budget by ${money(expenses - budget)}"
                        else "${money(budget - expenses)} left to spend", color = if (expenses > budget) Red else Green)
                } else Text("Set a budget to start monitoring your spending.", color = Muted)
            }
        }
        Button(onClick = onEdit, modifier = Modifier.fillMaxWidth()) { Text("Edit monthly budget") }
        Text("Tip: Review your spending categories regularly and adjust next month's limits based on your actual expenses.",
            color = Muted)
    }
}

@Composable
private fun ReportsScreen(modifier: Modifier, tx: List<TransactionEntity>, income: Long, expenses: Long, savings: Long) {
    val categories = tx.filter { it.type == "EXPENSE" }.groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.amountCents } }.toList().sortedByDescending { it.second }
    val daily = tx.filter { it.type == "EXPENSE" }.groupBy {
        SimpleDateFormat("d", Locale.US).format(Date(it.dateMillis))
    }.mapValues { it.value.sumOf { item -> item.amountCents } }
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 16.dp), contentPadding = PaddingValues(bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Monthly report", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReportLine("Total income", income, Green)
                    ReportLine("Total expenses", expenses, Red)
                    ReportLine("Net savings", savings, if (savings >= 0) Green else Red)
                }
            }
        }
        item {
            Card {
                Column(Modifier.padding(16.dp)) {
                    Text("Income and expenses", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    BarComparison(income, expenses)
                }
            }
        }
        item {
            Card {
                Column(Modifier.padding(16.dp)) {
                    Text("Expenses by category", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    if (categories.isEmpty()) Text("No expense data for this month.", color = Muted)
                    else categories.forEach { (category, amount) ->
                        Column(Modifier.padding(vertical = 5.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(category); Text(money(amount), fontWeight = FontWeight.SemiBold)
                            }
                            LinearProgressIndicator(
                                progress = { (amount.toFloat() / expenses.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(7.dp)
                            )
                        }
                    }
                }
            }
        }
        item {
            Card {
                Column(Modifier.padding(16.dp)) {
                    Text("Daily expense trend", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    if (daily.isEmpty()) Text("No daily expense data yet.", color = Muted)
                    else DailyBars(daily.toSortedMap(compareBy { it.toInt() }))
                }
            }
        }
        item {
            Card {
                Column(Modifier.padding(16.dp)) {
                    Text("Savings insight", fontWeight = FontWeight.Bold)
                    Text(if (savings >= 0) "You kept ${money(savings)} of this month's income after recorded expenses."
                        else "Your recorded expenses are ${money(-savings)} higher than your income this month.",
                        color = Muted)
                }
            }
        }
    }
}

@Composable
private fun ReportLine(label: String, amount: Long, color: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label); Text(money(amount), color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun BarComparison(income: Long, expenses: Long) {
    val max = maxOf(income, expenses, 1L).toFloat()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf("Income" to income, "Expenses" to expenses).forEach { (label, value) ->
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, color = Muted, fontSize = 13.sp)
                    Text(money(value), fontWeight = FontWeight.SemiBold)
                }
                Box(Modifier.fillMaxWidth().height(13.dp).background(Color(0xFFE9EEF0), RoundedCornerShape(20.dp))) {
                    Box(Modifier.fillMaxWidth(value / max).fillMaxHeight()
                        .background(if (label == "Income") Green else Red, RoundedCornerShape(20.dp)))
                }
            }
        }
    }
}

@Composable
private fun DailyBars(data: Map<String, Long>) {
    val max = (data.values.maxOrNull() ?: 1L).coerceAtLeast(1L).toFloat()
    Row(Modifier.fillMaxWidth().height(130.dp), horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.Bottom) {
        data.entries.takeLast(14).forEach { (day, amount) ->
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.BottomCenter) {
                    Box(Modifier.fillMaxWidth(.72f).fillMaxHeight((amount / max).coerceAtLeast(.04f))
                        .background(Green, RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp)))
                }
                Text(day, fontSize = 10.sp, color = Muted)
            }
        }
    }
}

@Composable
private fun TransactionRow(item: TransactionEntity) {
    val isIncome = item.type == "INCOME"
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).background(if (isIncome) PaleGreen else Color(0xFFFFECEA), CircleShape),
            contentAlignment = Alignment.Center) {
            Icon(if (isIncome) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward, null,
                tint = if (isIncome) Green else Red)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(item.title, fontWeight = FontWeight.SemiBold)
            Text("${item.category} · ${dayLabel(item.dateMillis)}", fontSize = 11.sp, color = Muted)
        }
        Text((if (isIncome) "+" else "-") + money(item.amountCents),
            color = if (isIncome) Green else Red, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.ReceiptLong, null, tint = Muted, modifier = Modifier.size(42.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun AddTransactionDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("EXPENSE") }
    var category by remember { mutableStateOf("Food") }
    var method by remember { mutableStateOf("Cash") }
    var note by remember { mutableStateOf("") }
    val categories = if (type == "INCOME") listOf("Salary", "Allowance", "Business", "Gift", "Other income")
        else listOf("Food", "Transportation", "Bills", "Shopping", "Health", "Education", "Entertainment", "Other")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add transaction") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = type == "EXPENSE", onClick = { type = "EXPENSE"; category = "Food" }, label = { Text("Expense") })
                    FilterChip(selected = type == "INCOME", onClick = { type = "INCOME"; category = "Salary" }, label = { Text("Income") })
                }
                OutlinedTextField(title, { title = it }, label = { Text("Description") }, singleLine = true)
                OutlinedTextField(amount, { amount = it }, label = { Text("Amount (PHP)") },
                    prefix = { Text("₱") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                Text("Category", fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    categories.take(3).forEach { c -> FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c, fontSize = 11.sp) }) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    categories.drop(3).take(3).forEach { c -> FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c, fontSize = 11.sp) }) }
                }
                OutlinedTextField(method, { method = it }, label = { Text("Payment method") }, singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text("Notes (optional)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(enabled = title.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0,
                onClick = { onSave(title.trim(), amount, type, category, method, note) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
