package com.silkysys.driver.domain.reportIssue.reportsHistory

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.reportIssue.reportsHistory.dto.ReportsHistoryResponse
import com.silkysys.driver.domain.reportIssue.reportsHistory.entity.ReportsHistoryEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *ShowReportIssuesRepo
 **/
interface ReportHistoryRepo {
    suspend fun getReportsHistory(): Flow<BaseResult<ReportsHistoryEntity, WrappedResponse<ReportsHistoryResponse>>>
}