package com.silkysys.driver.domain.reportIssue.submitReport

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.reportIssue.submitReport.dto.SubmitReportRequest
import com.silkysys.driver.data.reportIssue.submitReport.dto.SubmitReportResponse
import com.silkysys.driver.domain.reportIssue.submitReport.entity.SubmitReportEntity
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface SubmitReportRepo {
    suspend fun submitReportWithPicture(issueId: Int,description: String,image: MultipartBody.Part):
            Flow<BaseResult<SubmitReportEntity,WrappedResponse<SubmitReportResponse>>>

    suspend fun submitReportWithoutPicture(issueId: Int,description: String):
            Flow<BaseResult<SubmitReportEntity,WrappedResponse<SubmitReportResponse>>>
}