package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.reportIssue.reportsHistory.ReportsHistoryRepoImpl
import com.silkysys.driver.domain.reportIssue.reportsHistory.ReportHistoryRepo
import com.silkysys.driver.domain.reportIssue.reportsHistory.useCase.ReportsHistoryUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object ReportHistoryModule {

    @Provides
    @Singleton
    fun provideReportHistoryRepo(apiService: ApiService): ReportHistoryRepo{
        return ReportsHistoryRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideReportHistoryUseCase(reportHistoryRepo: ReportHistoryRepo): ReportsHistoryUseCase{
        return ReportsHistoryUseCase(reportHistoryRepo)
    }
}