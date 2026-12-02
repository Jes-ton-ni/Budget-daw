package com.seatech.mybudgettracker.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.seatech.mybudgettracker.data.repository.BudgetRepository
import com.seatech.mybudgettracker.data.repository.SavingsRepository
import com.seatech.mybudgettracker.data.repository.SettingsRepository
import com.seatech.mybudgettracker.data.repository.TransactionRepository
import com.seatech.mybudgettracker.domain.model.BudgetLevel
import com.seatech.mybudgettracker.domain.model.TransactionType
import com.seatech.mybudgettracker.domain.usecase.BudgetCalculator
import com.seatech.mybudgettracker.utils.CurrencyFormatter
import com.seatech.mybudgettracker.utils.DateUtils
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.util.concurrent.TimeUnit

@HiltWorker
class DailySummaryWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val savingsRepository: SavingsRepository,
    private val settingsRepository: SettingsRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = runCatching {
        val settings = settingsRepository.settings.first()
        if (!settings.notificationsEnabled) return@runCatching Result.success()

        val now = System.currentTimeMillis()
        val todayKey = DateUtils.dayKey(now)
        val ym = DateUtils.yearMonthOf(now)
        val transactions = transactionRepository.observeAll().first()

        val todayExpenses = transactions.filter {
            it.type == TransactionType.EXPENSE && DateUtils.dayKey(it.date) == todayKey
        }.sumOf { it.amountCents }
        NotificationHelper.show(
            applicationContext, 1001, "Daily spending summary",
            "You spent ${CurrencyFormatter.format(todayExpenses, settings.currencyCode)} today."
        )

        val monthExpenses = transactions.filter { it.date in DateUtils.monthRange(ym.year, ym.monthValue) }
            .filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents }
        val budget = budgetRepository.observeMonthlyBudget(ym.year, ym.monthValue).first()?.amountCents ?: 0L
        val level = BudgetCalculator.level(monthExpenses, budget)
        if (level == BudgetLevel.APPROACHING || level == BudgetLevel.WARNING || level == BudgetLevel.EXCEEDED) {
            val title = if (level == BudgetLevel.EXCEEDED) "Monthly budget exceeded" else "Budget warning"
            val body = if (budget > 0) {
                "${BudgetCalculator.usagePercent(monthExpenses, budget).toInt()}% of your ${CurrencyFormatter.format(budget, settings.currencyCode)} budget used."
            } else "You have exceeded your monthly budget."
            NotificationHelper.show(applicationContext, 1002, title, body)
        }

        savingsRepository.observeGoals().first().forEach { goal ->
            if (goal.targetCents > 0L && !goal.isArchived) {
                val percent = goal.savedCents * 100f / goal.targetCents
                if (percent >= 50f) {
                    NotificationHelper.show(
                        applicationContext, 2000 + goal.id.toInt(), "Savings goal progress",
                        "${goal.name}: ${percent.toInt()}% of ${CurrencyFormatter.format(goal.targetCents, settings.currencyCode)} saved."
                    )
                }
            }
        }

        if (LocalDate.now().dayOfMonth == 1) {
            val income = transactions.filter {
                it.type == TransactionType.INCOME && it.date in DateUtils.monthRange(
                    ym.year.minus(if (ym.monthValue == 1) 1 else 0),
                    if (ym.monthValue == 1) 12 else ym.monthValue - 1
                )
            }.sumOf { it.amountCents }
            val lastMonthExpenses = transactions.filter {
                it.type == TransactionType.EXPENSE && it.date in DateUtils.monthRange(
                    ym.year.minus(if (ym.monthValue == 1) 1 else 0),
                    if (ym.monthValue == 1) 12 else ym.monthValue - 1
                )
            }.sumOf { it.amountCents }
            NotificationHelper.show(
                applicationContext, 1003, "Monthly financial summary",
                "Last month: ${CurrencyFormatter.format(income, settings.currencyCode)} income, " +
                    "${CurrencyFormatter.format(lastMonthExpenses, settings.currencyCode)} expenses."
            )
        }

        settingsRepository.setLastDailySummaryDay(todayKey)
        Result.success()
    }.getOrElse { Result.failure() }

    companion object {
        private const val WORK_NAME = "daily_financial_summary"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<DailySummaryWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(1, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
