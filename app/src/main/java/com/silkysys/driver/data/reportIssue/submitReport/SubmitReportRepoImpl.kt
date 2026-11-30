package com.silkysys.driver.data.reportIssue.submitReport

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.reportIssue.submitReport.dto.SubmitReportRequest
import com.silkysys.driver.data.reportIssue.submitReport.dto.SubmitReportResponse
import com.silkysys.driver.domain.reportIssue.submitReport.SubmitReportRepo
import com.silkysys.driver.domain.reportIssue.submitReport.entity.SubmitReportEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MultipartBody
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class SubmitReportRepoImpl @Inject constructor(private val apiService: ApiService): SubmitReportRepo {
    override suspend fun submitReportWithPicture(issueId: Int,description: String,image: MultipartBody.Part):
            Flow<BaseResult<SubmitReportEntity, WrappedResponse<SubmitReportResponse>>> {
        return flow {
            val response= apiService.submitReportWithPicture(issueId,description,image)
            if (response.isSuccessful){
                val submitReportEntity= SubmitReportEntity(response.body()!!.message)
                emit(BaseResult.Success(submitReportEntity))
            }else{
                    val type= object : TypeToken<WrappedResponse<SubmitReportResponse>>(){}.type
                    val error: WrappedResponse<SubmitReportResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                    error.status= response.code()
                    emit(BaseResult.Error(error))
            }
        }
    }
    override suspend fun submitReportWithoutPicture(issueId: Int,description: String):
            Flow<BaseResult<SubmitReportEntity, WrappedResponse<SubmitReportResponse>>> {
        return flow {
            val response= apiService.submitReportWithoutPicture(issueId,description)
            if (response.isSuccessful){
                val submitReportEntity= SubmitReportEntity(response.body()!!.message)
                emit(BaseResult.Success(submitReportEntity))
            }else{
                val type= object : TypeToken<WrappedResponse<SubmitReportResponse>>(){}.type
                val error: WrappedResponse<SubmitReportResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }

}