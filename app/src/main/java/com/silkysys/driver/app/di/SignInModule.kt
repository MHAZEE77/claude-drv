package com.silkysys.driver.app.di

import com.silkysys.driver.data.authentication.signIn.SignInRepoImpl
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.signIn.SignInRepo
import com.silkysys.driver.domain.authentication.signIn.useCase.SignInUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 5/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object SignInModule {

    @Provides
    @Singleton
    fun provideSignInRepo(apiService: ApiService): SignInRepo{
        return SignInRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideSignInUseCase(signInRepo: SignInRepo): SignInUseCase{
        return SignInUseCase(signInRepo)
    }

}