package com.smartfinance.planner.di.modules

import com.smartfinance.planner.presentation.dashboard.DashboardViewModel
import com.smartfinance.planner.presentation.requirements.RequirementViewModel
import com.smartfinance.planner.presentation.planner.PlannerViewModel
import com.smartfinance.planner.presentation.history.HistoryViewModel
import com.smartfinance.planner.presentation.settings.SettingsViewModel
import com.smartfinance.planner.presentation.onboarding.OnboardingViewModel
import com.smartfinance.planner.domain.planner.usecase.GeneratePlanUseCase
import com.smartfinance.planner.domain.planner.usecase.ConfirmPurchaseUseCase
import com.smartfinance.planner.domain.common.repository.BalanceRepository
import com.smartfinance.planner.domain.common.repository.RequirementRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.ViewModelComponent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@Module
@InstallIn(ViewModelComponent::class)
object ViewModelModule {

    @Provides
    @HiltViewModel
    fun provideDashboardViewModel(
        balanceRepo: BalanceRepository
    ): DashboardViewModel = DashboardViewModel(balanceRepo)

    @Provides
    @HiltViewModel
    fun provideRequirementViewModel(
        requirementRepo: RequirementRepository
    ): RequirementViewModel = RequirementViewModel(requirementRepo)

    @Provides
    @HiltViewModel
    fun providePlannerViewModel(
        generatePlan: GeneratePlanUseCase,
        confirmPurchase: ConfirmPurchaseUseCase
    ): PlannerViewModel = PlannerViewModel(generatePlan, confirmPurchase)

    @Provides
    @HiltViewModel
    fun provideHistoryViewModel(
        balanceRepo: BalanceRepository,
        requirementRepo: RequirementRepository
    ): HistoryViewModel = HistoryViewModel(balanceRepo, requirementRepo)

    @Provides
    @HiltViewModel
    fun provideSettingsViewModel(): SettingsViewModel = SettingsViewModel()

    @Provides
    @HiltViewModel
    fun provideOnboardingViewModel(
        balanceRepo: BalanceRepository
    ): OnboardingViewModel = OnboardingViewModel(balanceRepo)
}