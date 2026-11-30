package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.allTasks.GetTasksRepoImpl
import com.silkysys.driver.domain.tasks.allTasks.GetTasksRepo
import com.silkysys.driver.domain.tasks.allTasks.useCase.GetTasksUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 8/7/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object GetTasksModule {

    @Provides
    @Singleton
    fun provideTasksRepo(apiService: ApiService): GetTasksRepo {
        return GetTasksRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideTasksUseCase(getTasksRepo: GetTasksRepo): GetTasksUseCase {
        return GetTasksUseCase(getTasksRepo)
    }
}