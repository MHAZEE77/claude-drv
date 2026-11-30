package com.silkysys.driver.domain.reportIssue.reportsHistory.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.reportIssue.reportsHistory.dto.ReportsHistoryResponse
import com.silkysys.driver.domain.reportIssue.reportsHistory.ReportHistoryRepo
import com.silkysys.driver.domain.reportIssue.reportsHistory.entity.ReportsHistoryEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ReportsHistoryUseCase @Inject constructor(private val reportIssuesRepo: ReportHistoryRepo) {

    suspend fun getReportsHistory(): Flow<BaseResult<ReportsHistoryEntity,WrappedResponse<ReportsHistoryResponse>>>{
       return reportIssuesRepo.getReportsHistory()
    }

}