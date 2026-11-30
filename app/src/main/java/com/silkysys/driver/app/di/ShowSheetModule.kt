package com.silkysys.driver.app.di

import com.silkysys.driver.data.deliverySheet.showOneSheet.ShowSheetRepoImpl
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.deliverySheet.showOneSheet.ShowSheetRepo
import com.silkysys.driver.domain.deliverySheet.showOneSheet.useCase.ShowSheetUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 7/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object ShowSheetModule {

    @Provides
    @Singleton
    fun provideShowSheetRepo(apiService: ApiService):ShowSheetRepo{
        return ShowSheetRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideShowSheetUseCase(showSheetRepo: ShowSheetRepo): ShowSheetUseCase{
        return ShowSheetUseCase(showSheetRepo)
    }
}