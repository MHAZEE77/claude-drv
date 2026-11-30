package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.cancelTask.CancelTaskRepoImpl
import com.silkysys.driver.domain.tasks.cancelTask.CancelTaskRepo
import com.silkysys.driver.domain.tasks.cancelTask.useCase.CancelTaskUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 8/15/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object CancelTaskModule {

    @Provides
    @Singleton
    fun provideCancelTaskRepo(apiService: ApiService): CancelTaskRepo{
        return CancelTaskRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideCancelTaskUseCase(cancelTaskRepo: CancelTaskRepo): CancelTaskUseCase{
        return CancelTaskUseCase((cancelTaskRepo))
    }

}