package com.seatech.mybudgettracker.data.repository;

import com.seatech.mybudgettracker.data.database.TransactionDao;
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
public final class TransactionRepository_Factory implements Factory<TransactionRepository> {
  private final Provider<TransactionDao> daoProvider;

  private TransactionRepository_Factory(Provider<TransactionDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public TransactionRepository get() {
    return newInstance(daoProvider.get());
  }

  public static TransactionRepository_Factory create(Provider<TransactionDao> daoProvider) {
    return new TransactionRepository_Factory(daoProvider);
  }

  public static TransactionRepository newInstance(TransactionDao dao) {
    return new TransactionRepository(dao);
  }
}
