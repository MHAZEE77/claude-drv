package com.silkysys.driver.app.di

import com.silkysys.driver.data.authentication.verifyCode.VerifyCodeRepoImpl
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.verifyCode.VerifyCodeRepo
import com.silkysys.driver.domain.authentication.verifyCode.useCase.VerifyCodeUseCase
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
object VerifyCodeModule {

    @Provides
    @Singleton
    fun provideVerifyCodeRepo(apiService: ApiService): VerifyCodeRepo{
        return VerifyCodeRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideVerifyCodeUseCase(verifyCodeRepo: VerifyCodeRepo):VerifyCodeUseCase{
        return VerifyCodeUseCase(verifyCodeRepo)
    }
}