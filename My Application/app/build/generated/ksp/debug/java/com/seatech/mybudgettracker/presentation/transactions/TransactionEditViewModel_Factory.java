package com.seatech.mybudgettracker.presentation.transactions;

import androidx.lifecycle.SavedStateHandle;
import com.seatech.mybudgettracker.data.repository.CategoryRepository;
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
public final class TransactionEditViewModel_Factory implements Factory<TransactionEditViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<CategoryRepository> categoryRepositoryProvider;

  private final Provider<FundRepository> fundRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private TransactionEditViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<CategoryRepository> categoryRepositoryProvider,
      Provider<FundRepository> fundRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.categoryRepositoryProvider = categoryRepositoryProvider;
    this.fundRepositoryProvider = fundRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  @Override
  public TransactionEditViewModel get() {
    return newInstance(savedStateHandleProvider.get(), transactionRepositoryProvider.get(), categoryRepositoryProvider.get(), fundRepositoryProvider.get(), settingsRepositoryProvider.get());
  }

  public static TransactionEditViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<CategoryRepository> categoryRepositoryProvider,
      Provider<FundRepository> fundRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new TransactionEditViewModel_Factory(savedStateHandleProvider, transactionRepositoryProvider, categoryRepositoryProvider, fundRepositoryProvider, settingsRepositoryProvider);
  }

  public static TransactionEditViewModel newInstance(SavedStateHandle savedStateHandle,
      TransactionRepository transactionRepository, CategoryRepository categoryRepository,
      FundRepository fundRepository, SettingsRepository settingsRepository) {
    return new TransactionEditViewModel(savedStateHandle, transactionRepository, categoryRepository, fundRepository, settingsRepository);
  }
}
