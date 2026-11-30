package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.performance.showPerformance.PerformanceRepoImpl
import com.silkysys.driver.domain.performance.showPerformance.PerformanceRepo
import com.silkysys.driver.domain.performance.showPerformance.useCase.PerformanceUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 10/4/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object PerformanceModule {

    @Provides
    @Singleton
    fun providePerformanceRepo(apiService: ApiService): PerformanceRepo{
        return PerformanceRepoImpl(apiService)
    }
    @Provides
    @Singleton
    fun providePerformanceUseCase(performanceRepo: PerformanceRepo): PerformanceUseCase{
        return PerformanceUseCase(performanceRepo)
    }
}