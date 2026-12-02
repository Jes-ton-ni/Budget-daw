package com.seatech.mybudgettracker.data.database

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BudgetDatabase = BudgetDatabase.get(context)

    @Provides
    fun provideTransactionDao(database: BudgetDatabase) = database.transactionDao()

    @Provides
    fun provideBudgetDao(database: BudgetDatabase) = database.budgetDao()

    @Provides
    fun provideCategoryDao(database: BudgetDatabase) = database.categoryDao()

    @Provides
    fun provideSavingsDao(database: BudgetDatabase) = database.savingsDao()

    @Provides
    fun provideFundDao(database: BudgetDatabase) = database.fundDao()
}
