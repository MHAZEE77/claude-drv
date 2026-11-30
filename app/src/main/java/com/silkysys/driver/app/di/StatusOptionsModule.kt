package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.completeOption.CompleteOptionsRepoImpl
import com.silkysys.driver.data.tasks.completeStatus.CompleteStatusRepoImpl
import com.silkysys.driver.domain.tasks.completeOptions.CompleteOptionsRepo
import com.silkysys.driver.domain.tasks.completeOptions.useCase.CompleteOptionsUseCase
import com.silkysys.driver.domain.tasks.completeStatus.CompleteStatusRepo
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
object StatusOptionsModule {

    @Provides
    @Singleton
    fun provideOptionsRepo(apiService: ApiService): CompleteOptionsRepo{
        return CompleteOptionsRepoImpl(apiService)
    }
    @Provides
    @Singleton
    fun provideOptionsUseCase(completeOptionsRepo: CompleteOptionsRepo):CompleteOptionsUseCase{
        return CompleteOptionsUseCase(completeOptionsRepo)
    }
}