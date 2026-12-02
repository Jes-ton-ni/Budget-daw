package com.seatech.mybudgettracker.presentation.backup;

import android.content.Context;
import com.seatech.mybudgettracker.data.repository.BackupRepository;
import com.seatech.mybudgettracker.data.repository.TransactionRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class BackupViewModel_Factory implements Factory<BackupViewModel> {
  private final Provider<Context> contextProvider;

  private final Provider<BackupRepository> backupRepositoryProvider;

  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private BackupViewModel_Factory(Provider<Context> contextProvider,
      Provider<BackupRepository> backupRepositoryProvider,
      Provider<TransactionRepository> transactionRepositoryProvider) {
    this.contextProvider = contextProvider;
    this.backupRepositoryProvider = backupRepositoryProvider;
    this.transactionRepositoryProvider = transactionRepositoryProvider;
  }

  @Override
  public BackupViewModel get() {
    return newInstance(contextProvider.get(), backupRepositoryProvider.get(), transactionRepositoryProvider.get());
  }

  public static BackupViewModel_Factory create(Provider<Context> contextProvider,
      Provider<BackupRepository> backupRepositoryProvider,
      Provider<TransactionRepository> transactionRepositoryProvider) {
    return new BackupViewModel_Factory(contextProvider, backupRepositoryProvider, transactionRepositoryProvider);
  }

  public static BackupViewModel newInstance(Context context, BackupRepository backupRepository,
      TransactionRepository transactionRepository) {
    return new BackupViewModel(context, backupRepository, transactionRepository);
  }
}
