package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.transactions.showTransactions.TransactionsRepoImpl
import com.silkysys.driver.domain.transactions.showTransactions.TransactionsRepo
import com.silkysys.driver.domain.transactions.showTransactions.useCase.TransactionsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 10/3/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object TransactionsModule {

    @Provides
    @Singleton
    fun provideTransactionsRepo(apiService: ApiService): TransactionsRepo{
        return TransactionsRepoImpl(apiService)
    }
    @Provides
    @Singleton
    fun provideTransactionsUseCase(transactionsRepo: TransactionsRepo):TransactionsUseCase{
        return  TransactionsUseCase(transactionsRepo)
    }
}