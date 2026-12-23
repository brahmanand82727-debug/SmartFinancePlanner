package com.smartfinance.planner.di.modules

import android.content.Context
import androidx.room.Room
import com.smartfinance.planner.data.local.database.AppDatabase
import com.smartfinance.planner.data.local.database.DatabaseMigrations
import com.smartfinance.planner.data.local.dao.*
import com.smartfinance.planner.data.local.database.RoomTransactionRunner
import com.smartfinance.planner.domain.common.TransactionRunner
import com.smartfinance.planner.domain.prep.repository.MeetingPrepRepository
import com.smartfinance.planner.data.repository.MeetingPrepRepositoryImpl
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
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "smartfinance.db"
        )
            .addMigrations(*DatabaseMigrations.ALL)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideBalanceDao(db: AppDatabase): BalanceDao = db.balanceDao()

    @Provides
    @Singleton
    fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()

    @Provides
    @Singleton
    fun provideRequirementDao(db: AppDatabase): RequirementDao = db.requirementDao()

    @Provides
    @Singleton
    fun provideTransactionRunner(db: AppDatabase): TransactionRunner = RoomTransactionRunner(db)

    @Provides
    @Singleton
    fun providePlanResultDao(db: AppDatabase): PlanResultDao = db.planResultDao()

    @Provides
    @Singleton
    fun providePersonDao(db: AppDatabase): PersonDao = db.personDao()

    @Provides
    @Singleton
    fun provideKhatabookDao(db: AppDatabase): KhatabookDao = db.khatabookDao()

    @Provides
    @Singleton
    fun provideExpenseDao(db: AppDatabase): ExpenseDao = db.expenseDao()

    @Provides
    @Singleton
    fun provideTalkingPointDao(db: AppDatabase): TalkingPointDao = db.talkingPointDao()

    @Provides
    @Singleton
    fun provideMeetingPrepRepository(
        personDao: PersonDao,
        talkingPointDao: TalkingPointDao
    ): MeetingPrepRepository = MeetingPrepRepositoryImpl(personDao, talkingPointDao)
}