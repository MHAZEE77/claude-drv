package com.silkysys.driver.app.di

import com.silkysys.driver.data.authentication.dashboard.DashboardRepoImpl
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.dashboard.DashboardRepo
import com.silkysys.driver.domain.authentication.dashboard.useCase.DashboardUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 10/22/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object DashboardModule {

    @Provides
    @Singleton
    fun provideDashboardRepo(apiService: ApiService): DashboardRepo{
        return DashboardRepoImpl(apiService)
    }
    @Provides
    @Singleton
    fun provideDashboardUseCase(dashboardRepo: DashboardRepo): DashboardUseCase{
        return DashboardUseCase(dashboardRepo)
    }
}