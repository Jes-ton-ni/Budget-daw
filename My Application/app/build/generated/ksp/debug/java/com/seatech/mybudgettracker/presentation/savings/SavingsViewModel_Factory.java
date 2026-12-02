package com.seatech.mybudgettracker.presentation.savings;

import com.seatech.mybudgettracker.data.repository.SavingsRepository;
import com.seatech.mybudgettracker.data.repository.SettingsRepository;
import com.seatech.mybudgettracker.data.repository.TransactionRepository;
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
public final class SavingsViewModel_Factory implements Factory<SavingsViewModel> {
  private final Provider<SavingsRepository> savingsRepositoryProvider;

  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<SavingsCalculatorUseCase> savingsCalculatorProvider;

  private SavingsViewModel_Factory(Provider<SavingsRepository> savingsRepositoryProvider,
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<SavingsCalculatorUseCase> savingsCalculatorProvider) {
    this.savingsRepositoryProvider = savingsRepositoryProvider;
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.savingsCalculatorProvider = savingsCalculatorProvider;
  }

  @Override
  public SavingsViewModel get() {
    return newInstance(savingsRepositoryProvider.get(), transactionRepositoryProvider.get(), settingsRepositoryProvider.get(), savingsCalculatorProvider.get());
  }

  public static SavingsViewModel_Factory create(
      Provider<SavingsRepository> savingsRepositoryProvider,
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<SavingsCalculatorUseCase> savingsCalculatorProvider) {
    return new SavingsViewModel_Factory(savingsRepositoryProvider, transactionRepositoryProvider, settingsRepositoryProvider, savingsCalculatorProvider);
  }

  public static SavingsViewModel newInstance(SavingsRepository savingsRepository,
      TransactionRepository transactionRepository, SettingsRepository settingsRepository,
      SavingsCalculatorUseCase savingsCalculator) {
    return new SavingsViewModel(savingsRepository, transactionRepository, settingsRepository, savingsCalculator);
  }
}
