package com.silkysys.driver.app.di

import com.silkysys.driver.data.deliverySheet.showDeliverySheet.ShowDeliverySheetRepoImpl
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.deliverySheet.showDeliverySheet.ShowDeliverySheetRepo
import com.silkysys.driver.domain.deliverySheet.showDeliverySheet.useCase.ShowDeliverySheetUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 7/17/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

@Module
@InstallIn(SingletonComponent::class)
object ShowDeliverySheetModule {

    @Singleton
    @Provides
    fun provideGetSheetRepo(apiService: ApiService): ShowDeliverySheetRepo{
        return ShowDeliverySheetRepoImpl(apiService)
    }
    @Singleton
    @Provides
    fun provideGetSheetUseCase(showDeliverySheetRepo: ShowDeliverySheetRepo): ShowDeliverySheetUseCase{
        return ShowDeliverySheetUseCase(showDeliverySheetRepo)
    }
}