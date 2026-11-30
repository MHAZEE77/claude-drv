package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.taskDetails.TaskDetailsRepoImpl
import com.silkysys.driver.domain.tasks.taskDetails.TaskDetailsRepo
import com.silkysys.driver.domain.tasks.taskDetails.useCase.TaskDetailsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 8/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object TaskDetailsModule {

    @Provides
    @Singleton
    fun provideTaskDetailsRepo(apiService: ApiService): TaskDetailsRepo{
        return  TaskDetailsRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideTaskDetailsUseCase(taskDetailsRepo: TaskDetailsRepo): TaskDetailsUseCase{
        return TaskDetailsUseCase(taskDetailsRepo)
    }
}