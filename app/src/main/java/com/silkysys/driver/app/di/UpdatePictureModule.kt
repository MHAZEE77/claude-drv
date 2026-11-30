package com.silkysys.driver.app.di

import com.silkysys.driver.data.authentication.updatePicture.UpdatePictureRepoImpl
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.updatePicture.UpdatePictureRepo
import com.silkysys.driver.domain.authentication.updatePicture.useCase.UpdatePictureUseCase
import com.silkysys.driver.domain.authentication.updateProfile.useCase.UpdateProfileUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 6/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object UpdatePictureModule {

    @Provides
    @Singleton
    fun provideUpdatePicRepo(apiService: ApiService): UpdatePictureRepo{
        return UpdatePictureRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideUpdatePicUseCase(updatePictureRepo: UpdatePictureRepo): UpdatePictureUseCase{
        return UpdatePictureUseCase(updatePictureRepo)
    }
}