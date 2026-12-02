package com.seatech.mybudgettracker.presentation.reports;

import com.seatech.mybudgettracker.data.repository.SettingsRepository;
import com.seatech.mybudgettracker.data.repository.TransactionRepository;
import com.seatech.mybudgettracker.domain.usecase.ReportsCalculator;
import com.seatech.mybudgettracker.domain.usecase.SavingsCalculatorUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class ReportsViewModel_Factory implements Factory<ReportsViewModel> {
  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<ReportsCalculator> reportsCalculatorProvider;

  private final Provider<SavingsCalculatorUseCase> savingsCalculatorProvider;

  private ReportsViewModel_Factory(Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<ReportsCalculator> reportsCalculatorProvider,
      Provider<SavingsCalculatorUseCase> savingsCalculatorProvider) {
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.reportsCalculatorProvider = reportsCalculatorProvider;
    this.savingsCalculatorProvider = savingsCalculatorProvider;
  }

  @Override
  public ReportsViewModel get() {
    return newInstance(transactionRepositoryProvider.get(), settingsRepositoryProvider.get(), reportsCalculatorProvider.get(), savingsCalculatorProvider.get());
  }

  public static ReportsViewModel_Factory create(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<ReportsCalculator> reportsCalculatorProvider,
      Provider<SavingsCalculatorUseCase> savingsCalculatorProvider) {
    return new ReportsViewModel_Factory(transactionRepositoryProvider, settingsRepositoryProvider, reportsCalculatorProvider, savingsCalculatorProvider);
  }

  public static ReportsViewModel newInstance(TransactionRepository transactionRepository,
      SettingsRepository settingsRepository, ReportsCalculator reportsCalculator,
      SavingsCalculatorUseCase savingsCalculator) {
    return new ReportsViewModel(transactionRepository, settingsRepository, reportsCalculator, savingsCalculator);
  }
}
