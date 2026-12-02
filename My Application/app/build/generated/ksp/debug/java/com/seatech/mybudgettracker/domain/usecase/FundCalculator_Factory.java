package com.seatech.mybudgettracker.domain.usecase;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class FundCalculator_Factory implements Factory<FundCalculator> {
  @Override
  public FundCalculator get() {
    return newInstance();
  }

  public static FundCalculator_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static FundCalculator newInstance() {
    return new FundCalculator();
  }

  private static final class InstanceHolder {
    static final FundCalculator_Factory INSTANCE = new FundCalculator_Factory();
  }
}
