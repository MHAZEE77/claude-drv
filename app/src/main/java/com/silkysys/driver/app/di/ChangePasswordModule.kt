package com.silkysys.driver.app.di

import com.silkysys.driver.data.authentication.changePassword.ChangePasswordRepoImpl
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.changePassword.ChangePasswordRepo
import com.silkysys.driver.domain.authentication.changePassword.useCase.ChangePasswordUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 5/31/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object ChangePasswordModule {

    @Provides
    @Singleton
    fun provideChangePassRepo(apiService: ApiService): ChangePasswordRepo{
        return ChangePasswordRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideChangePassUseCase(changePasswordRepo: ChangePasswordRepo): ChangePasswordUseCase{
        return ChangePasswordUseCase(changePasswordRepo)
    }

}