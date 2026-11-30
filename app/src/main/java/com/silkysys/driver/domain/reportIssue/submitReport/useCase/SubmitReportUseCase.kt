package com.silkysys.driver.domain.reportIssue.submitReport.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.reportIssue.submitReport.dto.SubmitReportRequest
import com.silkysys.driver.data.reportIssue.submitReport.dto.SubmitReportResponse
import com.silkysys.driver.domain.reportIssue.submitReport.SubmitReportRepo
import com.silkysys.driver.domain.reportIssue.submitReport.entity.SubmitReportEntity
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class SubmitReportUseCase @Inject constructor(private val submitReportRepo: SubmitReportRepo){
    suspend fun submitReportWithPicture(issueId: Int,description: String,image: MultipartBody.Part):
            Flow<BaseResult<SubmitReportEntity,WrappedResponse<SubmitReportResponse>>>{
        return submitReportRepo.submitReportWithPicture(issueId,description,image)
    }
    suspend fun submitReportWithoutPicture(issueId: Int,description: String):
            Flow<BaseResult<SubmitReportEntity,WrappedResponse<SubmitReportResponse>>>{
        return submitReportRepo.submitReportWithoutPicture(issueId,description)
    }
}