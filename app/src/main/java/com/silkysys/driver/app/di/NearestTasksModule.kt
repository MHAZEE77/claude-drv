package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.nearestTasks.NearestTasksRepoImpl
import com.silkysys.driver.domain.tasks.nearestTasks.NearestTasksRepo
import com.silkysys.driver.domain.tasks.nearestTasks.useCase.NearestTasksUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 9/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object NearestTasksModule {

    @Provides
    @Singleton
    fun provideNearestRepo(apiService: ApiService):NearestTasksRepo{
        return NearestTasksRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideNearestUseCase(nearestTasksRepo: NearestTasksRepo): NearestTasksUseCase{
        return NearestTasksUseCase(nearestTasksRepo)
    }
}