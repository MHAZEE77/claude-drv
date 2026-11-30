package com.silkysys.driver.domain.reportIssue.reportTypes

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.reportIssue.reportTypes.dto.ReportTypesResponse
import com.silkysys.driver.domain.reportIssue.reportTypes.entity.ReportTypesEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface ReportTypesRepo {
    suspend fun getReportTypes(): Flow<BaseResult<ReportTypesEntity,WrappedListResponse<ReportTypesResponse>>>
}