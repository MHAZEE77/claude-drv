package com.silkysys.driver.app.di

import com.silkysys.driver.data.authentication.createNewPassword.CreateNewPasswordRepoImpl
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.createNewPassword.CreateNewPasswordRepo
import com.silkysys.driver.domain.authentication.createNewPassword.useCase.CreateNewPasswordUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object CreateNewPasswordModule {


    @Provides
    @Singleton
    fun provideCreateNewPasswordRepo(apiService: ApiService):
            CreateNewPasswordRepo{
        return CreateNewPasswordRepoImpl(apiService)
    }
    @Provides
    @Singleton
    fun provideCreateNewPassword(createNewPasswordRepo: CreateNewPasswordRepo):
            CreateNewPasswordUseCase{
        return CreateNewPasswordUseCase(createNewPasswordRepo)
    }
}