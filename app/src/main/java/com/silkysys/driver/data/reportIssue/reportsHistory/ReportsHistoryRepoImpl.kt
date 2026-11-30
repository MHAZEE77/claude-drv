package com.silkysys.driver.data.reportIssue.reportsHistory

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.reportIssue.reportsHistory.dto.ReportsHistoryResponse
import com.silkysys.driver.domain.reportIssue.reportsHistory.ReportHistoryRepo
import com.silkysys.driver.domain.reportIssue.reportsHistory.entity.ReportsHistoryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

class ReportsHistoryRepoImpl @Inject constructor(private val apiService: ApiService) :
    ReportHistoryRepo {
    override suspend fun getReportsHistory(): Flow<BaseResult<ReportsHistoryEntity, WrappedResponse<ReportsHistoryResponse>>>{
        return flow {
            val response= apiService.getReportsHistory()
             val opened= ArrayList<ReportsHistoryEntity.Opened>()
             val closed= ArrayList<ReportsHistoryEntity.Closed>()
             val resolved= ArrayList<ReportsHistoryEntity.Resolved>()
            if (response.isSuccessful){
                response.body()?.data?.opened?.forEach {
                    opened.add(ReportsHistoryEntity.Opened( it.id,it.issueName,it.description,it.imageUrl,it.created_at))}
                response.body()?.data?.closed?.forEach {
                    closed.add(ReportsHistoryEntity.Closed( it.id,it.issueName,it.description,it.imageUrl,it.created_at))}
                response.body()?.data?.resolved?.forEach {
                    resolved.add(ReportsHistoryEntity.Resolved(  it.id,it.issueName,it.description,it.imageUrl,it.created_at))}
                val reportsHistoryEntity = ReportsHistoryEntity(opened,closed,resolved)
                emit(BaseResult.Success(reportsHistoryEntity))
            }else{
            val type= object :TypeToken<WrappedResponse<ReportsHistoryResponse>>(){}.type
            val error:WrappedResponse<ReportsHistoryResponse> =
                Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status=response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}