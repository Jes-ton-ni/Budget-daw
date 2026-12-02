package com.seatech.mybudgettracker.data.repository;

import com.seatech.mybudgettracker.data.database.FundDao;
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
public final class FundRepository_Factory implements Factory<FundRepository> {
  private final Provider<FundDao> daoProvider;

  private FundRepository_Factory(Provider<FundDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public FundRepository get() {
    return newInstance(daoProvider.get());
  }

  public static FundRepository_Factory create(Provider<FundDao> daoProvider) {
    return new FundRepository_Factory(daoProvider);
  }

  public static FundRepository newInstance(FundDao dao) {
    return new FundRepository(dao);
  }
}
