package com.seatech.mybudgettracker;

import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.hilt.work.HiltWorkerFactory;
import androidx.hilt.work.WorkerAssistedFactory;
import androidx.hilt.work.WorkerFactoryModule_ProvideFactoryFactory;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.work.ListenableWorker;
import androidx.work.WorkerParameters;
import com.seatech.mybudgettracker.data.database.BudgetDao;
import com.seatech.mybudgettracker.data.database.BudgetDatabase;
import com.seatech.mybudgettracker.data.database.CategoryDao;
import com.seatech.mybudgettracker.data.database.DatabaseModule_ProvideBudgetDaoFactory;
import com.seatech.mybudgettracker.data.database.DatabaseModule_ProvideCategoryDaoFactory;
import com.seatech.mybudgettracker.data.database.DatabaseModule_ProvideDatabaseFactory;
import com.seatech.mybudgettracker.data.database.DatabaseModule_ProvideFundDaoFactory;
import com.seatech.mybudgettracker.data.database.DatabaseModule_ProvideSavingsDaoFactory;
import com.seatech.mybudgettracker.data.database.DatabaseModule_ProvideTransactionDaoFactory;
import com.seatech.mybudgettracker.data.database.FundDao;
import com.seatech.mybudgettracker.data.database.SavingsDao;
import com.seatech.mybudgettracker.data.database.TransactionDao;
import com.seatech.mybudgettracker.data.repository.BackupRepository;
import com.seatech.mybudgettracker.data.repository.BudgetRepository;
import com.seatech.mybudgettracker.data.repository.CategoryRepository;
import com.seatech.mybudgettracker.data.repository.FundRepository;
import com.seatech.mybudgettracker.data.repository.SavingsRepository;
import com.seatech.mybudgettracker.data.repository.SettingsRepository;
import com.seatech.mybudgettracker.data.repository.TransactionRepository;
import com.seatech.mybudgettracker.domain.usecase.DashboardCalculator;
import com.seatech.mybudgettracker.domain.usecase.FundCalculator;
import com.seatech.mybudgettracker.domain.usecase.ReportsCalculator;
import com.seatech.mybudgettracker.domain.usecase.SavingsCalculatorUseCase;
import com.seatech.mybudgettracker.notifications.DailySummaryWorker;
import com.seatech.mybudgettracker.notifications.DailySummaryWorker_AssistedFactory;
import com.seatech.mybudgettracker.presentation.auth.AuthViewModel;
import com.seatech.mybudgettracker.presentation.auth.AuthViewModel_HiltModules;
import com.seatech.mybudgettracker.presentation.auth.AuthViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.seatech.mybudgettracker.presentation.auth.AuthViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.seatech.mybudgettracker.presentation.backup.BackupViewModel;
import com.seatech.mybudgettracker.presentation.backup.BackupViewModel_HiltModules;
import com.seatech.mybudgettracker.presentation.backup.BackupViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.seatech.mybudgettracker.presentation.backup.BackupViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.seatech.mybudgettracker.presentation.budget.BudgetViewModel;
import com.seatech.mybudgettracker.presentation.budget.BudgetViewModel_HiltModules;
import com.seatech.mybudgettracker.presentation.budget.BudgetViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.seatech.mybudgettracker.presentation.budget.BudgetViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.seatech.mybudgettracker.presentation.dashboard.DashboardViewModel;
import com.seatech.mybudgettracker.presentation.dashboard.DashboardViewModel_HiltModules;
import com.seatech.mybudgettracker.presentation.dashboard.DashboardViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.seatech.mybudgettracker.presentation.dashboard.DashboardViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.seatech.mybudgettracker.presentation.funds.FundsViewModel;
import com.seatech.mybudgettracker.presentation.funds.FundsViewModel_HiltModules;
import com.seatech.mybudgettracker.presentation.funds.FundsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.seatech.mybudgettracker.presentation.funds.FundsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.seatech.mybudgettracker.presentation.reports.ReportsViewModel;
import com.seatech.mybudgettracker.presentation.reports.ReportsViewModel_HiltModules;
import com.seatech.mybudgettracker.presentation.reports.ReportsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.seatech.mybudgettracker.presentation.reports.ReportsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.seatech.mybudgettracker.presentation.savings.SavingsViewModel;
import com.seatech.mybudgettracker.presentation.savings.SavingsViewModel_HiltModules;
import com.seatech.mybudgettracker.presentation.savings.SavingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.seatech.mybudgettracker.presentation.savings.SavingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.seatech.mybudgettracker.presentation.settings.SettingsViewModel;
import com.seatech.mybudgettracker.presentation.settings.SettingsViewModel_HiltModules;
import com.seatech.mybudgettracker.presentation.settings.SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.seatech.mybudgettracker.presentation.settings.SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.seatech.mybudgettracker.presentation.transactions.TransactionEditViewModel;
import com.seatech.mybudgettracker.presentation.transactions.TransactionEditViewModel_HiltModules;
import com.seatech.mybudgettracker.presentation.transactions.TransactionEditViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.seatech.mybudgettracker.presentation.transactions.TransactionEditViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.seatech.mybudgettracker.presentation.transactions.TransactionsViewModel;
import com.seatech.mybudgettracker.presentation.transactions.TransactionsViewModel_HiltModules;
import com.seatech.mybudgettracker.presentation.transactions.TransactionsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.seatech.mybudgettracker.presentation.transactions.TransactionsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.SingleCheck;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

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
public final class DaggerMyBudgetApp_HiltComponents_SingletonC {
  private DaggerMyBudgetApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public MyBudgetApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements MyBudgetApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public MyBudgetApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements MyBudgetApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public MyBudgetApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements MyBudgetApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public MyBudgetApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements MyBudgetApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public MyBudgetApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements MyBudgetApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public MyBudgetApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements MyBudgetApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public MyBudgetApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements MyBudgetApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public MyBudgetApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends MyBudgetApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends MyBudgetApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    FragmentCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends MyBudgetApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends MyBudgetApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    ActivityCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(MapBuilder.<String, Boolean>newMapBuilder(10).put(AuthViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, AuthViewModel_HiltModules.KeyModule.provide()).put(BackupViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, BackupViewModel_HiltModules.KeyModule.provide()).put(BudgetViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, BudgetViewModel_HiltModules.KeyModule.provide()).put(DashboardViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, DashboardViewModel_HiltModules.KeyModule.provide()).put(FundsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, FundsViewModel_HiltModules.KeyModule.provide()).put(ReportsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ReportsViewModel_HiltModules.KeyModule.provide()).put(SavingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SavingsViewModel_HiltModules.KeyModule.provide()).put(SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SettingsViewModel_HiltModules.KeyModule.provide()).put(TransactionEditViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, TransactionEditViewModel_HiltModules.KeyModule.provide()).put(TransactionsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, TransactionsViewModel_HiltModules.KeyModule.provide()).build());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }
  }

  private static final class ViewModelCImpl extends MyBudgetApp_HiltComponents.ViewModelC {
    private final SavedStateHandle savedStateHandle;

    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    Provider<AuthViewModel> authViewModelProvider;

    Provider<BackupViewModel> backupViewModelProvider;

    Provider<BudgetViewModel> budgetViewModelProvider;

    Provider<DashboardViewModel> dashboardViewModelProvider;

    Provider<FundsViewModel> fundsViewModelProvider;

    Provider<ReportsViewModel> reportsViewModelProvider;

    Provider<SavingsViewModel> savingsViewModelProvider;

    Provider<SettingsViewModel> settingsViewModelProvider;

    Provider<TransactionEditViewModel> transactionEditViewModelProvider;

    Provider<TransactionsViewModel> transactionsViewModelProvider;

    ViewModelCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        SavedStateHandle savedStateHandleParam, ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.savedStateHandle = savedStateHandleParam;
      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.authViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.backupViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.budgetViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.dashboardViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.fundsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.reportsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.savingsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.settingsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
      this.transactionEditViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 8);
      this.transactionsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 9);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(MapBuilder.<String, javax.inject.Provider<ViewModel>>newMapBuilder(10).put(AuthViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (authViewModelProvider))).put(BackupViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (backupViewModelProvider))).put(BudgetViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (budgetViewModelProvider))).put(DashboardViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (dashboardViewModelProvider))).put(FundsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (fundsViewModelProvider))).put(ReportsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (reportsViewModelProvider))).put(SavingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (savingsViewModelProvider))).put(SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (settingsViewModelProvider))).put(TransactionEditViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (transactionEditViewModelProvider))).put(TransactionsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (transactionsViewModelProvider))).build());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // com.seatech.mybudgettracker.presentation.auth.AuthViewModel
          return (T) new AuthViewModel(singletonCImpl.settingsRepositoryProvider.get());

          case 1: // com.seatech.mybudgettracker.presentation.backup.BackupViewModel
          return (T) new BackupViewModel(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.backupRepositoryProvider.get(), singletonCImpl.transactionRepositoryProvider.get());

          case 2: // com.seatech.mybudgettracker.presentation.budget.BudgetViewModel
          return (T) new BudgetViewModel(singletonCImpl.budgetRepositoryProvider.get(), singletonCImpl.transactionRepositoryProvider.get(), singletonCImpl.categoryRepositoryProvider.get(), singletonCImpl.settingsRepositoryProvider.get());

          case 3: // com.seatech.mybudgettracker.presentation.dashboard.DashboardViewModel
          return (T) new DashboardViewModel(singletonCImpl.transactionRepositoryProvider.get(), singletonCImpl.budgetRepositoryProvider.get(), singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.fundRepositoryProvider.get(), new DashboardCalculator(), new FundCalculator());

          case 4: // com.seatech.mybudgettracker.presentation.funds.FundsViewModel
          return (T) new FundsViewModel(singletonCImpl.fundRepositoryProvider.get(), singletonCImpl.transactionRepositoryProvider.get(), new FundCalculator(), singletonCImpl.settingsRepositoryProvider.get());

          case 5: // com.seatech.mybudgettracker.presentation.reports.ReportsViewModel
          return (T) new ReportsViewModel(singletonCImpl.transactionRepositoryProvider.get(), singletonCImpl.settingsRepositoryProvider.get(), new ReportsCalculator(), new SavingsCalculatorUseCase());

          case 6: // com.seatech.mybudgettracker.presentation.savings.SavingsViewModel
          return (T) new SavingsViewModel(singletonCImpl.savingsRepositoryProvider.get(), singletonCImpl.transactionRepositoryProvider.get(), singletonCImpl.settingsRepositoryProvider.get(), new SavingsCalculatorUseCase());

          case 7: // com.seatech.mybudgettracker.presentation.settings.SettingsViewModel
          return (T) new SettingsViewModel(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.settingsRepositoryProvider.get());

          case 8: // com.seatech.mybudgettracker.presentation.transactions.TransactionEditViewModel
          return (T) new TransactionEditViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.transactionRepositoryProvider.get(), singletonCImpl.categoryRepositoryProvider.get(), singletonCImpl.fundRepositoryProvider.get(), singletonCImpl.settingsRepositoryProvider.get());

          case 9: // com.seatech.mybudgettracker.presentation.transactions.TransactionsViewModel
          return (T) new TransactionsViewModel(singletonCImpl.transactionRepositoryProvider.get(), singletonCImpl.fundRepositoryProvider.get(), singletonCImpl.settingsRepositoryProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends MyBudgetApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends MyBudgetApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }
  }

  private static final class SingletonCImpl extends MyBudgetApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    Provider<BudgetDatabase> provideDatabaseProvider;

    Provider<TransactionRepository> transactionRepositoryProvider;

    Provider<BudgetRepository> budgetRepositoryProvider;

    Provider<SavingsRepository> savingsRepositoryProvider;

    Provider<SettingsRepository> settingsRepositoryProvider;

    Provider<DailySummaryWorker_AssistedFactory> dailySummaryWorker_AssistedFactoryProvider;

    Provider<CategoryRepository> categoryRepositoryProvider;

    Provider<FundRepository> fundRepositoryProvider;

    Provider<BackupRepository> backupRepositoryProvider;

    SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    TransactionDao transactionDao() {
      return DatabaseModule_ProvideTransactionDaoFactory.provideTransactionDao(provideDatabaseProvider.get());
    }

    BudgetDao budgetDao() {
      return DatabaseModule_ProvideBudgetDaoFactory.provideBudgetDao(provideDatabaseProvider.get());
    }

    SavingsDao savingsDao() {
      return DatabaseModule_ProvideSavingsDaoFactory.provideSavingsDao(provideDatabaseProvider.get());
    }

    Map<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>> mapOfStringAndProviderOfWorkerAssistedFactoryOf(
        ) {
      return Collections.<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>>singletonMap("com.seatech.mybudgettracker.notifications.DailySummaryWorker", ((Provider) (dailySummaryWorker_AssistedFactoryProvider)));
    }

    HiltWorkerFactory hiltWorkerFactory() {
      return WorkerFactoryModule_ProvideFactoryFactory.provideFactory(mapOfStringAndProviderOfWorkerAssistedFactoryOf());
    }

    CategoryDao categoryDao() {
      return DatabaseModule_ProvideCategoryDaoFactory.provideCategoryDao(provideDatabaseProvider.get());
    }

    FundDao fundDao() {
      return DatabaseModule_ProvideFundDaoFactory.provideFundDao(provideDatabaseProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.provideDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<BudgetDatabase>(singletonCImpl, 2));
      this.transactionRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<TransactionRepository>(singletonCImpl, 1));
      this.budgetRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<BudgetRepository>(singletonCImpl, 3));
      this.savingsRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<SavingsRepository>(singletonCImpl, 4));
      this.settingsRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<SettingsRepository>(singletonCImpl, 5));
      this.dailySummaryWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<DailySummaryWorker_AssistedFactory>(singletonCImpl, 0));
      this.categoryRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<CategoryRepository>(singletonCImpl, 7));
      this.fundRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<FundRepository>(singletonCImpl, 8));
      this.backupRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<BackupRepository>(singletonCImpl, 6));
    }

    @Override
    public void injectMyBudgetApp(MyBudgetApp myBudgetApp) {
      injectMyBudgetApp2(myBudgetApp);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private MyBudgetApp injectMyBudgetApp2(MyBudgetApp instance) {
      MyBudgetApp_MembersInjector.injectWorkerFactory(instance, hiltWorkerFactory());
      return instance;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // com.seatech.mybudgettracker.notifications.DailySummaryWorker_AssistedFactory
          return (T) new DailySummaryWorker_AssistedFactory() {
            @Override
            public DailySummaryWorker create(Context context, WorkerParameters params) {
              return new DailySummaryWorker(context, params, singletonCImpl.transactionRepositoryProvider.get(), singletonCImpl.budgetRepositoryProvider.get(), singletonCImpl.savingsRepositoryProvider.get(), singletonCImpl.settingsRepositoryProvider.get());
            }
          };

          case 1: // com.seatech.mybudgettracker.data.repository.TransactionRepository
          return (T) new TransactionRepository(singletonCImpl.transactionDao());

          case 2: // com.seatech.mybudgettracker.data.database.BudgetDatabase
          return (T) DatabaseModule_ProvideDatabaseFactory.provideDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 3: // com.seatech.mybudgettracker.data.repository.BudgetRepository
          return (T) new BudgetRepository(singletonCImpl.budgetDao());

          case 4: // com.seatech.mybudgettracker.data.repository.SavingsRepository
          return (T) new SavingsRepository(singletonCImpl.savingsDao());

          case 5: // com.seatech.mybudgettracker.data.repository.SettingsRepository
          return (T) new SettingsRepository(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 6: // com.seatech.mybudgettracker.data.repository.BackupRepository
          return (T) new BackupRepository(singletonCImpl.transactionRepositoryProvider.get(), singletonCImpl.budgetRepositoryProvider.get(), singletonCImpl.categoryRepositoryProvider.get(), singletonCImpl.savingsRepositoryProvider.get(), singletonCImpl.fundRepositoryProvider.get(), singletonCImpl.settingsRepositoryProvider.get());

          case 7: // com.seatech.mybudgettracker.data.repository.CategoryRepository
          return (T) new CategoryRepository(singletonCImpl.categoryDao());

          case 8: // com.seatech.mybudgettracker.data.repository.FundRepository
          return (T) new FundRepository(singletonCImpl.fundDao());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
