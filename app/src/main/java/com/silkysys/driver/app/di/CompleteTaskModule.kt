package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.completeTask.CompleteTaskRepoImpl
import com.silkysys.driver.domain.tasks.completeTask.CompleteTaskRepo
import com.silkysys.driver.domain.tasks.completeTask.useCase.CompleteTaskUseCase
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
object CompleteTaskModule {

    @Provides
    @Singleton
    fun provideCompleteTaskRepo(apiService: ApiService): CompleteTaskRepo{
        return CompleteTaskRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideCompleteTaskUseCase(completeTaskRepo: CompleteTaskRepo): CompleteTaskUseCase{
        return CompleteTaskUseCase(completeTaskRepo)
    }
}