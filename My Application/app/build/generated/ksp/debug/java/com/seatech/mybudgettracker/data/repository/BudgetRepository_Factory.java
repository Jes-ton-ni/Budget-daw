package com.seatech.mybudgettracker.data.repository;

import com.seatech.mybudgettracker.data.database.BudgetDao;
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
public final class BudgetRepository_Factory implements Factory<BudgetRepository> {
  private final Provider<BudgetDao> daoProvider;

  private BudgetRepository_Factory(Provider<BudgetDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public BudgetRepository get() {
    return newInstance(daoProvider.get());
  }

  public static BudgetRepository_Factory create(Provider<BudgetDao> daoProvider) {
    return new BudgetRepository_Factory(daoProvider);
  }

  public static BudgetRepository newInstance(BudgetDao dao) {
    return new BudgetRepository(dao);
  }
}
