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
public final class ReportsCalculator_Factory implements Factory<ReportsCalculator> {
  @Override
  public ReportsCalculator get() {
    return newInstance();
  }

  public static ReportsCalculator_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static ReportsCalculator newInstance() {
    return new ReportsCalculator();
  }

  private static final class InstanceHolder {
    static final ReportsCalculator_Factory INSTANCE = new ReportsCalculator_Factory();
  }
}
