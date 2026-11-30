package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.vehicle.submitOdometer.submitOdometer.SubmitOdometerRepoImpl
import com.silkysys.driver.domain.vehicle.submitOdometer.SubmitOdometerRepo
import com.silkysys.driver.domain.vehicle.submitOdometer.useCase.SubmitOdometerUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 7/4/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

@Module
@InstallIn(SingletonComponent::class)
object SubmitOdometerModule {

    @Provides
    @Singleton
    fun provideSubmitOdometerRepo(apiService: ApiService): SubmitOdometerRepo {
        return SubmitOdometerRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideSubmitOdometerUseCase(submitOdometerRepo: SubmitOdometerRepo): SubmitOdometerUseCase {
        return SubmitOdometerUseCase(submitOdometerRepo)
    }

}