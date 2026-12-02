package com.seatech.mybudgettracker.presentation.transactions;

import com.seatech.mybudgettracker.data.repository.FundRepository;
import com.seatech.mybudgettracker.data.repository.SettingsRepository;
import com.seatech.mybudgettracker.data.repository.TransactionRepository;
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
public final class TransactionsViewModel_Factory implements Factory<TransactionsViewModel> {
  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<FundRepository> fundRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private TransactionsViewModel_Factory(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<FundRepository> fundRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.fundRepositoryProvider = fundRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  @Override
  public TransactionsViewModel get() {
    return newInstance(transactionRepositoryProvider.get(), fundRepositoryProvider.get(), settingsRepositoryProvider.get());
  }

  public static TransactionsViewModel_Factory create(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<FundRepository> fundRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new TransactionsViewModel_Factory(transactionRepositoryProvider, fundRepositoryProvider, settingsRepositoryProvider);
  }

  public static TransactionsViewModel newInstance(TransactionRepository transactionRepository,
      FundRepository fundRepository, SettingsRepository settingsRepository) {
    return new TransactionsViewModel(transactionRepository, fundRepository, settingsRepository);
  }
}
