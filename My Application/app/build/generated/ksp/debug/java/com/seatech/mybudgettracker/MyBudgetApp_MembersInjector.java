package com.seatech.mybudgettracker;

import androidx.hilt.work.HiltWorkerFactory;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class MyBudgetApp_MembersInjector implements MembersInjector<MyBudgetApp> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  private MyBudgetApp_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
  }

  @Override
  public void injectMembers(MyBudgetApp instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
  }

  public static MembersInjector<MyBudgetApp> create(
      Provider<HiltWorkerFactory> workerFactoryProvider) {
    return new MyBudgetApp_MembersInjector(workerFactoryProvider);
  }

  @InjectedFieldSignature("com.seatech.mybudgettracker.MyBudgetApp.workerFactory")
  public static void injectWorkerFactory(MyBudgetApp instance, HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }
}
