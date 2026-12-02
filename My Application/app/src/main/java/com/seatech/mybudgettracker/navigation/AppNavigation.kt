package com.seatech.mybudgettracker.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.seatech.mybudgettracker.presentation.backup.BackupScreen
import com.seatech.mybudgettracker.presentation.budget.BudgetScreen
import com.seatech.mybudgettracker.presentation.dashboard.DashboardScreen
import com.seatech.mybudgettracker.presentation.funds.FundsScreen
import com.seatech.mybudgettracker.presentation.reports.ReportsScreen
import com.seatech.mybudgettracker.presentation.savings.SavingsScreen
import com.seatech.mybudgettracker.presentation.settings.SettingsScreen
import com.seatech.mybudgettracker.presentation.transactions.TransactionEditScreen
import com.seatech.mybudgettracker.presentation.transactions.TransactionsScreen

private data class BottomItem(val route: String, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    BottomItem(Routes.DASHBOARD, "Dashboard", Icons.Default.Dashboard),
    BottomItem(Routes.TRANSACTIONS, "Transactions", Icons.Default.ReceiptLong),
    BottomItem(Routes.BUDGET, "Budget", Icons.Default.ShoppingCart),
    BottomItem(Routes.SAVINGS, "Savings", Icons.Default.Savings),
    BottomItem(Routes.REPORTS, "Reports", Icons.Default.Assessment),
    BottomItem(Routes.FUNDS, "Funds", Icons.Default.AccountBalanceWallet)
)

@Composable
fun AppNavigation(onLockNow: () -> Unit) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = { navController.navigateToTab(item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = Routes.DASHBOARD, modifier = Modifier.padding(padding)) {
            composable(Routes.DASHBOARD) { DashboardScreen(navController) }
            composable(Routes.TRANSACTIONS) { TransactionsScreen(navController) }
            composable(Routes.BUDGET) { BudgetScreen() }
            composable(Routes.SAVINGS) { SavingsScreen() }
            composable(Routes.REPORTS) { ReportsScreen() }
            composable(Routes.FUNDS) { FundsScreen() }
            composable(Routes.SETTINGS) { SettingsScreen(navController, onLockNow) }
            composable(Routes.BACKUP) { BackupScreen(navController) }
            composable(
                route = Routes.EDIT_TRANSACTION,
                arguments = listOf(
                    navArgument("transactionId") { type = NavType.StringType },
                    navArgument("initialType") { type = NavType.StringType; defaultValue = "" }
                )
            ) {
                TransactionEditScreen(navController)
            }
        }
    }
}

/**
 * Switches bottom-nav tabs deterministically.
 *
 * `saveState`/`restoreState` combined with `launchSingleTop` can leave a stale
 * back-stack entry after visiting a non-tab screen (settings, editor, backup), which
 * made the Dashboard tab appear unresponsive. Clearing everything above the start
 * destination and keeping a single instance avoids that.
 */
fun NavController.navigateToTab(route: String) {
    if (currentDestination?.route == route) return
    navigate(route) {
        popUpTo(graph.findStartDestination().id)
        launchSingleTop = true
    }
}

fun NavController.openSettings() = navigate(Routes.SETTINGS)
