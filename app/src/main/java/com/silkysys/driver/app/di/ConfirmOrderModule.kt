package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.confirmOrder.ConfirmOrderRepoImpl
import com.silkysys.driver.domain.tasks.confirmOrder.ConfirmOrderRepo
import com.silkysys.driver.domain.tasks.confirmOrder.useCase.ConfirmOrderUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 5/21/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object ConfirmOrderModule {


    @Provides
    @Singleton
    fun provideConfirmOrderRepo(apiService: ApiService): ConfirmOrderRepo{
        return ConfirmOrderRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun  provideConfirmOrderUseCase(confirmOrderRepo: ConfirmOrderRepo): ConfirmOrderUseCase{
        return ConfirmOrderUseCase(confirmOrderRepo)
    }

}