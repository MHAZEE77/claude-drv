package com.silkysys.driver.app.di

import com.silkysys.driver.data.authentication.updateProfile.UpdateProfileRepoImpl
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.updateProfile.UpdateProfileRepo
import com.silkysys.driver.domain.authentication.updateProfile.useCase.UpdateProfileUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 6/11/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object UpdateProfileModule {

    @Provides
    @Singleton
    fun provideUpdateRepo(apiService: ApiService): UpdateProfileRepo{
        return UpdateProfileRepoImpl(apiService)
    }
    @Provides
    @Singleton
    fun provideUpdateUseCase(updateProfileRepo: UpdateProfileRepo): UpdateProfileUseCase{
        return UpdateProfileUseCase(updateProfileRepo)
    }

}