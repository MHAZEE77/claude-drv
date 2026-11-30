package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.collectItems.CollectItemsRepoImpl
import com.silkysys.driver.data.tasks.exceptions.ExceptionReasonsRepoImpl
import com.silkysys.driver.domain.tasks.collectItems.CollectItemsRepo
import com.silkysys.driver.domain.tasks.collectItems.useCase.CollectItemsUseCase
import com.silkysys.driver.domain.tasks.exceptions.ExceptionReasonsRepo
import com.silkysys.driver.domain.tasks.exceptions.useCase.GetExceptionReasonsUseCase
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
object CollectMoneyRepo {
    @Provides
    @Singleton
    fun provideCollectItemsRepo(apiService: ApiService): CollectItemsRepo {
        return CollectItemsRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideExceptionReasonsRepo(apiService: ApiService): ExceptionReasonsRepo =
        ExceptionReasonsRepoImpl(apiService)

    @Provides
    @Singleton
    fun provideGetExceptionReasonsUseCase(exceptionReasonsRepo: ExceptionReasonsRepo): GetExceptionReasonsUseCase =
        GetExceptionReasonsUseCase(exceptionReasonsRepo)

    @Provides
    @Singleton
    fun provideCollectItemsUseCase(collectItemsRepo: CollectItemsRepo): CollectItemsUseCase {
        return CollectItemsUseCase(collectItemsRepo)
    }
}