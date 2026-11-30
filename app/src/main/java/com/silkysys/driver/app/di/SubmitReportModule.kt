package com.silkysys.driver.app.di

import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.reportIssue.submitReport.SubmitReportRepoImpl
import com.silkysys.driver.domain.reportIssue.submitReport.SubmitReportRepo
import com.silkysys.driver.domain.reportIssue.submitReport.useCase.SubmitReportUseCase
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
object SubmitReportModule {


    @Provides
    @Singleton
    fun provideSubmitReportRepo(apiService: ApiService): SubmitReportRepo{
        return SubmitReportRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideSubmitReportUseCase(submitReportRepo: SubmitReportRepo): SubmitReportUseCase{
        return SubmitReportUseCase(submitReportRepo)
    }
}