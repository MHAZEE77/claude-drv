package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.scanPackage.ScanPackageRepoImpl
import com.silkysys.driver.domain.tasks.scanPackage.ScanPackageRepo
import com.silkysys.driver.domain.tasks.scanPackage.useCase.ScanPackageUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 5/20/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object ScanPackageModule {

    @Provides
    @Singleton
    fun provideScanPackageRepo(apiService: ApiService): ScanPackageRepo{
        return ScanPackageRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideScanPackageUseCase(scanPackageRepo: ScanPackageRepo): ScanPackageUseCase{
        return ScanPackageUseCase(scanPackageRepo)
    }

}