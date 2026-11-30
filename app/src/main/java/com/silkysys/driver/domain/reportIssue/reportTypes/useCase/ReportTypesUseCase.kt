package com.silkysys.driver.domain.reportIssue.reportTypes.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.reportIssue.reportTypes.dto.ReportTypesResponse
import com.silkysys.driver.domain.reportIssue.reportTypes.ReportTypesRepo
import com.silkysys.driver.domain.reportIssue.reportTypes.entity.ReportTypesEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ReportTypesUseCase @Inject constructor(private val reportTypesRepo: ReportTypesRepo){
    suspend fun getReportTypes(): Flow<BaseResult<ReportTypesEntity, WrappedListResponse<ReportTypesResponse>>> {
        return reportTypesRepo.getReportTypes()
    }
}