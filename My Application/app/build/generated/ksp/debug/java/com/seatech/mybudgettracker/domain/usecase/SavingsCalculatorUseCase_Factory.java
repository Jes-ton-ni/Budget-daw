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
public final class SavingsCalculatorUseCase_Factory implements Factory<SavingsCalculatorUseCase> {
  @Override
  public SavingsCalculatorUseCase get() {
    return newInstance();
  }

  public static SavingsCalculatorUseCase_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static SavingsCalculatorUseCase newInstance() {
    return new SavingsCalculatorUseCase();
  }

  private static final class InstanceHolder {
    static final SavingsCalculatorUseCase_Factory INSTANCE = new SavingsCalculatorUseCase_Factory();
  }
}
