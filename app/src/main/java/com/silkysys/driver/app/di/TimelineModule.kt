package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.timeline.GetTimelineRepoImpl
import com.silkysys.driver.domain.tasks.timeline.GetTimelineRepo
import com.silkysys.driver.domain.tasks.timeline.useCase.GetTimelineUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TimelineModule {

    @Provides
    fun provideGetTimelineRepo(apiService: ApiService): GetTimelineRepo =
        GetTimelineRepoImpl(apiService)

    @Provides
    fun provideGetTimelineUseCase(getTimelineRepo: GetTimelineRepo): GetTimelineUseCase =
        GetTimelineUseCase(getTimelineRepo)
}