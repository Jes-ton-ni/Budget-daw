package com.seatech.mybudgettracker.data.repository;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class BackupRepository_Factory implements Factory<BackupRepository> {
  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<BudgetRepository> budgetRepositoryProvider;

  private final Provider<CategoryRepository> categoryRepositoryProvider;

  private final Provider<SavingsRepository> savingsRepositoryProvider;

  private final Provider<FundRepository> fundRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private BackupRepository_Factory(Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<BudgetRepository> budgetRepositoryProvider,
      Provider<CategoryRepository> categoryRepositoryProvider,
      Provider<SavingsRepository> savingsRepositoryProvider,
      Provider<FundRepository> fundRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.budgetRepositoryProvider = budgetRepositoryProvider;
    this.categoryRepositoryProvider = categoryRepositoryProvider;
    this.savingsRepositoryProvider = savingsRepositoryProvider;
    this.fundRepositoryProvider = fundRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  @Override
  public BackupRepository get() {
    return newInstance(transactionRepositoryProvider.get(), budgetRepositoryProvider.get(), categoryRepositoryProvider.get(), savingsRepositoryProvider.get(), fundRepositoryProvider.get(), settingsRepositoryProvider.get());
  }

  public static BackupRepository_Factory create(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<BudgetRepository> budgetRepositoryProvider,
      Provider<CategoryRepository> categoryRepositoryProvider,
      Provider<SavingsRepository> savingsRepositoryProvider,
      Provider<FundRepository> fundRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new BackupRepository_Factory(transactionRepositoryProvider, budgetRepositoryProvider, categoryRepositoryProvider, savingsRepositoryProvider, fundRepositoryProvider, settingsRepositoryProvider);
  }

  public static BackupRepository newInstance(TransactionRepository transactionRepository,
      BudgetRepository budgetRepository, CategoryRepository categoryRepository,
      SavingsRepository savingsRepository, FundRepository fundRepository,
      SettingsRepository settingsRepository) {
    return new BackupRepository(transactionRepository, budgetRepository, categoryRepository, savingsRepository, fundRepository, settingsRepository);
  }
}
