package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.reportIssue.reportTypes.ReportTypesRepoImpl
import com.silkysys.driver.data.reportIssue.reportsHistory.ReportsHistoryRepoImpl
import com.silkysys.driver.domain.reportIssue.reportTypes.ReportTypesRepo
import com.silkysys.driver.domain.reportIssue.reportTypes.useCase.ReportTypesUseCase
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
object ReportTypesModule {

    @Provides
    @Singleton
    fun provideReportTypesRepo(apiService: ApiService): ReportTypesRepo{
        return ReportTypesRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideReportTypesUseCase(reportsTypesRepo: ReportTypesRepo):ReportTypesUseCase{
        return ReportTypesUseCase(reportsTypesRepo)
    }


}