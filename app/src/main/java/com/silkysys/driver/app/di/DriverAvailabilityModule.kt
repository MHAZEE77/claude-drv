package com.silkysys.driver.app.di

import com.silkysys.driver.data.authentication.driverAvailability.DriverAvailabilityRepoImpl
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.driverAvailability.DriverAvailabilityRepo
import com.silkysys.driver.domain.authentication.driverAvailability.useCase.DriverAvailabilityUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 6/12/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object DriverAvailabilityModule {

    @Provides
    @Singleton
    fun provideDriverAvailabilityRepo(apiService: ApiService): DriverAvailabilityRepo{
        return DriverAvailabilityRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideDriverAvailabilityUseCase(driverAvailabilityRepo: DriverAvailabilityRepo): DriverAvailabilityUseCase{
        return DriverAvailabilityUseCase(driverAvailabilityRepo)
    }

}