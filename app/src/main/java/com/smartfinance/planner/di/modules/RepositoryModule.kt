package com.smartfinance.planner.di.modules

import com.smartfinance.planner.data.local.dao.BalanceDao
import com.smartfinance.planner.data.local.dao.ExpenseDao
import com.smartfinance.planner.data.local.dao.KhatabookDao
import com.smartfinance.planner.data.local.dao.PlanResultDao
import com.smartfinance.planner.data.local.dao.RequirementDao
import com.smartfinance.planner.data.local.dao.TransactionDao
import com.smartfinance.planner.data.repository.BalanceRepositoryImpl
import com.smartfinance.planner.data.repository.PlanResultRepositoryImpl
import com.smartfinance.planner.data.repository.RequirementRepositoryImpl
import com.smartfinance.planner.data.export.BackupRepositoryImpl
import com.smartfinance.planner.domain.backup.BackupRepository
import com.smartfinance.planner.domain.common.repository.BalanceRepository
import com.smartfinance.planner.domain.common.repository.PlanResultRepository
import com.smartfinance.planner.domain.common.repository.RequirementRepository
import com.smartfinance.planner.domain.khatabook.repository.KhatabookRepository
import com.smartfinance.planner.data.repository.KhatabookRepositoryImpl
import com.smartfinance.planner.domain.expense.repository.ExpenseRepository
import com.smartfinance.planner.data.repository.ExpenseRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideBalanceRepository(
        dao: BalanceDao,
        txDao: TransactionDao
    ): BalanceRepository = BalanceRepositoryImpl(dao, txDao)

    @Provides
    @Singleton
    fun provideRequirementRepository(
        dao: RequirementDao
    ): RequirementRepository = RequirementRepositoryImpl(dao)

    @Provides
    @Singleton
    fun provideKhatabookRepository(
        dao: KhatabookDao
    ): KhatabookRepository = KhatabookRepositoryImpl(dao)

    @Provides
    @Singleton
    fun providePlanResultRepository(
        dao: PlanResultDao
    ): PlanResultRepository = PlanResultRepositoryImpl(dao)

    @Provides
    @Singleton
    fun provideExpenseRepository(
        dao: ExpenseDao
    ): ExpenseRepository = ExpenseRepositoryImpl(dao)

    @Provides
    @Singleton
    fun provideBackupRepository(
        balanceDao: BalanceDao,
        transactionDao: TransactionDao,
        requirementDao: RequirementDao,
        planResultDao: PlanResultDao,
        transactionRunner: com.smartfinance.planner.domain.common.TransactionRunner
    ): BackupRepository = BackupRepositoryImpl(
        balanceDao, transactionDao, requirementDao, planResultDao, transactionRunner
    )
}