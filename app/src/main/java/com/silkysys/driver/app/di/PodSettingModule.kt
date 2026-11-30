package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.pod.PodRepoImpl
import com.silkysys.driver.domain.tasks.pod.PodRepo
import com.silkysys.driver.domain.tasks.pod.useCase.PodUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 8/22/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object PodSettingModule {

    @Provides
    @Singleton
    fun providePodRepo(apiService: ApiService): PodRepo{
        return PodRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun providePodUseCase(podRepo: PodRepo): PodUseCase{
        return PodUseCase(podRepo)
    }
}