package com.silkysys.driver.app.di

import com.silkysys.driver.data.deliverySheet.assignSheet.AssignSheetRepoImpl
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.deliverySheet.assignSheet.AssignSheetRepo
import com.silkysys.driver.domain.deliverySheet.assignSheet.useCase.AssignSheetUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 7/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object AssignSheetModule {

    @Provides
    @Singleton
    fun provideAssignSheetRepo(apiService: ApiService): AssignSheetRepo{
        return AssignSheetRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideAssignSheetUseCase(assignSheetRepo: AssignSheetRepo): AssignSheetUseCase{
        return AssignSheetUseCase(assignSheetRepo)
    }

}