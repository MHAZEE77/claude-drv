package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.rateTask.RateTaskRepoImpl
import com.silkysys.driver.domain.tasks.rateTask.RateTaskRepo
import com.silkysys.driver.domain.tasks.rateTask.useCase.RateTaskUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 8/30/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object RateModule {

    @Provides
    @Singleton
    fun provideRateRepo(apiService: ApiService):RateTaskRepo{
        return RateTaskRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideRateUseCase(rateTaskRepo: RateTaskRepo): RateTaskUseCase{
        return RateTaskUseCase(rateTaskRepo)
    }
}