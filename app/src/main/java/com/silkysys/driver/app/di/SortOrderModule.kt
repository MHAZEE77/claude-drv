package com.silkysys.driver.app.di

import androidx.core.view.WindowInsetsCompat.Type.InsetsType
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.sortOrder.SortOrderRepoImpl
import com.silkysys.driver.domain.tasks.sortOrder.SortOrderRepo
import com.silkysys.driver.domain.tasks.sortOrder.useCases.GetSortedOrderUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SortOrderModule {

    @Provides
    @Singleton
    fun provideSortOrderRepo(apiService: ApiService): SortOrderRepo =
        SortOrderRepoImpl(apiService)

    @Provides
    @Singleton
    fun provideGetSortOrderUseCase(sortOrderRepo: SortOrderRepo): GetSortedOrderUseCase =
        GetSortedOrderUseCase(sortOrderRepo)
}