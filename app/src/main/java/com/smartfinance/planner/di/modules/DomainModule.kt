package com.smartfinance.planner.di.modules

import com.smartfinance.planner.domain.common.TransactionRunner
import com.smartfinance.planner.domain.planner.KnapsackEngine
import com.smartfinance.planner.domain.planner.usecase.GeneratePlanUseCase
import com.smartfinance.planner.domain.planner.usecase.ConfirmPurchaseUseCase
import com.smartfinance.planner.domain.common.repository.BalanceRepository
import com.smartfinance.planner.domain.common.repository.RequirementRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DomainModule {

    @Provides
    @Singleton
    fun provideKnapsackEngine(): KnapsackEngine = KnapsackEngine()

    @Provides
    @Singleton
    fun provideGeneratePlanUseCase(
        engine: KnapsackEngine,
        reqRepo: RequirementRepository,
        balRepo: BalanceRepository
    ): GeneratePlanUseCase = GeneratePlanUseCase(engine, reqRepo, balRepo)

    @Provides
    @Singleton
    fun provideConfirmPurchaseUseCase(
        reqRepo: RequirementRepository,
        balRepo: BalanceRepository,
        transactionRunner: TransactionRunner
    ): ConfirmPurchaseUseCase = ConfirmPurchaseUseCase(reqRepo, balRepo, transactionRunner)
}