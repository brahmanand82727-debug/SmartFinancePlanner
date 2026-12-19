package com.smartfinance.planner.di

import android.content.Context
import android.content.SharedPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Single source of truth for shared preferences name/key constants so
 * MainActivity.kt and every ViewModel cannot drift onto a different prefs file.
 */
object AppPrefs {
    const val PREFS_NAME = "SmartFinancePrefs"
    const val KEY_FIRST_LAUNCH = "first_launch"
    const val KEY_DARK_THEME = "dark_theme"
}

/**
 * Shared, application-wide [SharedPreferences] backed by [AppPrefs.PREFS_NAME].
 * Provided here (not duplicated per module) so the binding is consistent everywhere.
 */
@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences(AppPrefs.PREFS_NAME, Context.MODE_PRIVATE)
}