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
public final class DashboardCalculator_Factory implements Factory<DashboardCalculator> {
  @Override
  public DashboardCalculator get() {
    return newInstance();
  }

  public static DashboardCalculator_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static DashboardCalculator newInstance() {
    return new DashboardCalculator();
  }

  private static final class InstanceHolder {
    static final DashboardCalculator_Factory INSTANCE = new DashboardCalculator_Factory();
  }
}
