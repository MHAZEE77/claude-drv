package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.completeStatus.CompleteStatusRepoImpl
import com.silkysys.driver.domain.tasks.completeStatus.CompleteStatusRepo
import com.silkysys.driver.domain.tasks.completeStatus.useCase.CompleteStatusUseCase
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
object CompleteStatusModule {

    @Provides
    @Singleton
    fun provideStatusRepo(apiService: ApiService): CompleteStatusRepo{
        return CompleteStatusRepoImpl(apiService)
    }
    @Provides
    @Singleton
    fun provideStatusUseCase(completeStatusRepo: CompleteStatusRepo): CompleteStatusUseCase{
        return CompleteStatusUseCase(completeStatusRepo)
    }

}