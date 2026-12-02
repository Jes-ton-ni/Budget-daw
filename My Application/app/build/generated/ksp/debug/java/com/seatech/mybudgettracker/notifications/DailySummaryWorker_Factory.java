package com.seatech.mybudgettracker.notifications;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.seatech.mybudgettracker.data.repository.BudgetRepository;
import com.seatech.mybudgettracker.data.repository.SavingsRepository;
import com.seatech.mybudgettracker.data.repository.SettingsRepository;
import com.seatech.mybudgettracker.data.repository.TransactionRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class DailySummaryWorker_Factory {
  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<BudgetRepository> budgetRepositoryProvider;

  private final Provider<SavingsRepository> savingsRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private DailySummaryWorker_Factory(Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<BudgetRepository> budgetRepositoryProvider,
      Provider<SavingsRepository> savingsRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.budgetRepositoryProvider = budgetRepositoryProvider;
    this.savingsRepositoryProvider = savingsRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  public DailySummaryWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, transactionRepositoryProvider.get(), budgetRepositoryProvider.get(), savingsRepositoryProvider.get(), settingsRepositoryProvider.get());
  }

  public static DailySummaryWorker_Factory create(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<BudgetRepository> budgetRepositoryProvider,
      Provider<SavingsRepository> savingsRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new DailySummaryWorker_Factory(transactionRepositoryProvider, budgetRepositoryProvider, savingsRepositoryProvider, settingsRepositoryProvider);
  }

  public static DailySummaryWorker newInstance(Context context, WorkerParameters params,
      TransactionRepository transactionRepository, BudgetRepository budgetRepository,
      SavingsRepository savingsRepository, SettingsRepository settingsRepository) {
    return new DailySummaryWorker(context, params, transactionRepository, budgetRepository, savingsRepository, settingsRepository);
  }
}
