package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.vehicle.submitFuel.SubmitFuelRepoImpl
import com.silkysys.driver.domain.vehicle.submitFuel.SubmitFuelRepo
import com.silkysys.driver.domain.vehicle.submitFuel.useCase.SubmitFuelUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 4/1/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object SubmitFuelModule {

    @Provides
    @Singleton
    fun provideSubmitFuelRepo(apiService: ApiService): SubmitFuelRepo{
        return  SubmitFuelRepoImpl(apiService)
    }
    @Provides
    @Singleton
    fun provideSubmitFuelUseCase(submitFuelRepo: SubmitFuelRepo): SubmitFuelUseCase{
        return SubmitFuelUseCase(submitFuelRepo)
    }
}