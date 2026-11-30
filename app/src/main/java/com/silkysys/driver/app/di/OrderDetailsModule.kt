package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.getOrderDetails.GetOrderDetailsRepoImpl
import com.silkysys.driver.domain.tasks.getOrderDetails.GetOrderDetailsRepo
import com.silkysys.driver.domain.tasks.getOrderDetails.useCase.GetOrderDetailsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 5/14/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object OrderDetailsModule {

    @Provides
    @Singleton
    fun provideOrderDetailsRepo(apiService: ApiService):GetOrderDetailsRepo{
        return  GetOrderDetailsRepoImpl(apiService)
    }
    @Provides
    @Singleton
    fun orderDetailsUseCase(orderDetailsRepo: GetOrderDetailsRepo): GetOrderDetailsUseCase{
        return GetOrderDetailsUseCase(orderDetailsRepo)
    }

}