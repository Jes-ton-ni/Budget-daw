package com.seatech.mybudgettracker.presentation.auth;

import com.seatech.mybudgettracker.data.repository.SettingsRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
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
public final class AuthViewModel_Factory implements Factory<AuthViewModel> {
  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private AuthViewModel_Factory(Provider<SettingsRepository> settingsRepositoryProvider) {
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  @Override
  public AuthViewModel get() {
    return newInstance(settingsRepositoryProvider.get());
  }

  public static AuthViewModel_Factory create(
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new AuthViewModel_Factory(settingsRepositoryProvider);
  }

  public static AuthViewModel newInstance(SettingsRepository settingsRepository) {
    return new AuthViewModel(settingsRepository);
  }
}
