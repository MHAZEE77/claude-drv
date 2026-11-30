package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.vehicle.showVehicle.ShowVehicleRepoImpl
import com.silkysys.driver.domain.vehicle.showVehicle.ShowVehicleRepo
import com.silkysys.driver.domain.vehicle.showVehicle.useCase.ShowVehicleUseCase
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
object VehicleModule {
    @Provides
    @Singleton
    fun provideVehicleRepo(apiService: ApiService): ShowVehicleRepo{
        return ShowVehicleRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideVehicleUseCase(vehicleRepo: ShowVehicleRepo): ShowVehicleUseCase{
        return ShowVehicleUseCase(vehicleRepo)
    }
}