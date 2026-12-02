package com.seatech.mybudgettracker.presentation.funds;

import com.seatech.mybudgettracker.data.repository.FundRepository;
import com.seatech.mybudgettracker.data.repository.SettingsRepository;
import com.seatech.mybudgettracker.data.repository.TransactionRepository;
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
public final class FundsViewModel_Factory implements Factory<FundsViewModel> {
  private final Provider<FundRepository> fundRepositoryProvider;

  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<FundCalculator> calculatorProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private FundsViewModel_Factory(Provider<FundRepository> fundRepositoryProvider,
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<FundCalculator> calculatorProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    this.fundRepositoryProvider = fundRepositoryProvider;
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.calculatorProvider = calculatorProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  @Override
  public FundsViewModel get() {
    return newInstance(fundRepositoryProvider.get(), transactionRepositoryProvider.get(), calculatorProvider.get(), settingsRepositoryProvider.get());
  }

  public static FundsViewModel_Factory create(Provider<FundRepository> fundRepositoryProvider,
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<FundCalculator> calculatorProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new FundsViewModel_Factory(fundRepositoryProvider, transactionRepositoryProvider, calculatorProvider, settingsRepositoryProvider);
  }

  public static FundsViewModel newInstance(FundRepository fundRepository,
      TransactionRepository transactionRepository, FundCalculator calculator,
      SettingsRepository settingsRepository) {
    return new FundsViewModel(fundRepository, transactionRepository, calculator, settingsRepository);
  }
}
