package com.silkysys.driver.app.di

import com.silkysys.driver.data.authentication.profile.UserRepoImpl
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.profile.UserRepo
import com.silkysys.driver.domain.authentication.profile.useCase.UserUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 5/30/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object UserModule {

    @Provides
    @Singleton
    fun provideUserRepo(apiService: ApiService): UserRepo{
        return UserRepoImpl(apiService)
    }
    
    @Provides
    @Singleton
    fun provideUserUserCase(userRepo: UserRepo): UserUseCase{
        return UserUseCase(userRepo)
    }

}