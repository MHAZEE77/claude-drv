package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.taskArrival.TaskArrivalRepoImpl
import com.silkysys.driver.domain.tasks.taskArrival.TaskArrivalRepo
import com.silkysys.driver.domain.tasks.taskArrival.useCase.TaskArrivalUseCase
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
object TaskArrivalModule {

    @Provides
    @Singleton
    fun provideTaskArrivalRepo(apiService: ApiService): TaskArrivalRepo{
        return TaskArrivalRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideTaskArrivalUseCase(taskArrivalRepo: TaskArrivalRepo): TaskArrivalUseCase{
        return TaskArrivalUseCase(taskArrivalRepo)
    }

}