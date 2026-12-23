package com.smartfinance.planner.di.modules

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import com.smartfinance.planner.BuildConfig
import com.smartfinance.planner.data.updater.GithubApiUpdateSource
import com.smartfinance.planner.data.updater.ManifestUpdateSource
import com.smartfinance.planner.data.updater.UpdateChecker
import com.smartfinance.planner.data.updater.UpdateSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UpdateModule {

    @Provides
    @Singleton
    fun provideUpdateSource(): UpdateSource {
        val manifestUrl = BuildConfig.UPDATE_MANIFEST_URL.trim()
        return if (manifestUrl.isNotEmpty()) {
            ManifestUpdateSource(manifestUrl)
        } else {
            GithubApiUpdateSource(BuildConfig.VERSION_CODE)
        }
    }

    @Provides
    @Singleton
    fun provideUpdateChecker(@ApplicationContext context: Context, source: UpdateSource): UpdateChecker =
        UpdateChecker(context, source)
}
