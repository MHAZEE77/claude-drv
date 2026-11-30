package com.silkysys.driver.app.di

import com.silkysys.driver.data.deliverySheet.confirmSheet.ConfirmSheetRepoImpl
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.deliverySheet.confirmSheet.ConfirmSheetRepo
import com.silkysys.driver.domain.deliverySheet.confirmSheet.useCase.ConfirmSheetUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 7/26/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object ConfirmSheetModule {


    @Provides
    @Singleton
    fun provideConfirmSheetRepo(apiService: ApiService): ConfirmSheetRepo{
        return ConfirmSheetRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideConfirmSheetUseCase(confirmSheetRepo: ConfirmSheetRepo): ConfirmSheetUseCase{
        return ConfirmSheetUseCase(confirmSheetRepo)
    }
}