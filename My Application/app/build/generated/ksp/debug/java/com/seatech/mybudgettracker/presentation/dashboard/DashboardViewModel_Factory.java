package com.seatech.mybudgettracker.presentation.dashboard;

import com.seatech.mybudgettracker.data.repository.BudgetRepository;
import com.seatech.mybudgettracker.data.repository.FundRepository;
import com.seatech.mybudgettracker.data.repository.SettingsRepository;
import com.seatech.mybudgettracker.data.repository.TransactionRepository;
import com.seatech.mybudgettracker.domain.usecase.DashboardCalculator;
import com.seatech.mybudgettracker.domain.usecase.FundCalculator;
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
public final class DashboardViewModel_Factory implements Factory<DashboardViewModel> {
  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<BudgetRepository> budgetRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<FundRepository> fundRepositoryProvider;

  private final Provider<DashboardCalculator> calculatorProvider;

  private final Provider<FundCalculator> fundCalculatorProvider;

  private DashboardViewModel_Factory(Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<BudgetRepository> budgetRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<FundRepository> fundRepositoryProvider,
      Provider<DashboardCalculator> calculatorProvider,
      Provider<FundCalculator> fundCalculatorProvider) {
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.budgetRepositoryProvider = budgetRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.fundRepositoryProvider = fundRepositoryProvider;
    this.calculatorProvider = calculatorProvider;
    this.fundCalculatorProvider = fundCalculatorProvider;
  }

  @Override
  public DashboardViewModel get() {
    return newInstance(transactionRepositoryProvider.get(), budgetRepositoryProvider.get(), settingsRepositoryProvider.get(), fundRepositoryProvider.get(), calculatorProvider.get(), fundCalculatorProvider.get());
  }

  public static DashboardViewModel_Factory create(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<BudgetRepository> budgetRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<FundRepository> fundRepositoryProvider,
      Provider<DashboardCalculator> calculatorProvider,
      Provider<FundCalculator> fundCalculatorProvider) {
    return new DashboardViewModel_Factory(transactionRepositoryProvider, budgetRepositoryProvider, settingsRepositoryProvider, fundRepositoryProvider, calculatorProvider, fundCalculatorProvider);
  }

  public static DashboardViewModel newInstance(TransactionRepository transactionRepository,
      BudgetRepository budgetRepository, SettingsRepository settingsRepository,
      FundRepository fundRepository, DashboardCalculator calculator,
      FundCalculator fundCalculator) {
    return new DashboardViewModel(transactionRepository, budgetRepository, settingsRepository, fundRepository, calculator, fundCalculator);
  }
}
