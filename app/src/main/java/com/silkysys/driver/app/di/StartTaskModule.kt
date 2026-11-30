package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.startTask.StartTaskRepoImpl
import com.silkysys.driver.domain.tasks.startTask.StartTaskRepo
import com.silkysys.driver.domain.tasks.startTask.useCase.StartTaskUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object StartTaskModule {

    @Provides
    @Singleton
    fun provideStartTaskRepo(apiService: ApiService): StartTaskRepo{
        return StartTaskRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideStartTaskUseCase(startTaskRepo: StartTaskRepo): StartTaskUseCase{
        return StartTaskUseCase(startTaskRepo)
    }

}