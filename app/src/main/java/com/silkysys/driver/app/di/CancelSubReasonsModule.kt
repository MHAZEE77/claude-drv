package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.cancelReasons.CancelReasonsRepoImpl
import com.silkysys.driver.data.tasks.cancelSubReasons.CancelSubReasonsRepoImpl
import com.silkysys.driver.domain.tasks.cancelReasons.CancelReasonsRepo
import com.silkysys.driver.domain.tasks.cancelReasons.useCase.CancelReasonsUseCase
import com.silkysys.driver.domain.tasks.cancelSubReasons.CancelSubReasonsRepo
import com.silkysys.driver.domain.tasks.cancelSubReasons.useCase.CancelSubReasonsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object CancelSubReasonsModule {

    @Provides
    @Singleton
    fun provideSubReasonsRepo(apiService: ApiService): CancelSubReasonsRepo {
        return CancelSubReasonsRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideReasonsUseCase(cancelReasonsRepo: CancelSubReasonsRepo): CancelSubReasonsUseCase {
        return CancelSubReasonsUseCase(cancelReasonsRepo)
    }
}