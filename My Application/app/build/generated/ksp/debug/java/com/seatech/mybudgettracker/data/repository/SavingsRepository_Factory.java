package com.seatech.mybudgettracker.data.repository;

import com.seatech.mybudgettracker.data.database.SavingsDao;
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
public final class SavingsRepository_Factory implements Factory<SavingsRepository> {
  private final Provider<SavingsDao> daoProvider;

  private SavingsRepository_Factory(Provider<SavingsDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public SavingsRepository get() {
    return newInstance(daoProvider.get());
  }

  public static SavingsRepository_Factory create(Provider<SavingsDao> daoProvider) {
    return new SavingsRepository_Factory(daoProvider);
  }

  public static SavingsRepository newInstance(SavingsDao dao) {
    return new SavingsRepository(dao);
  }
}
