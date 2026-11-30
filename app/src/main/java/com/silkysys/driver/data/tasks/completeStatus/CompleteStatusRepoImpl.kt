package com.silkysys.driver.data.tasks.completeStatus

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.completeStatus.dto.CompleteStatusResponse
import com.silkysys.driver.domain.tasks.completeStatus.CompleteStatusRepo
import com.silkysys.driver.domain.tasks.completeStatus.entity.CompleteStatusEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/29/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class CompleteStatusRepoImpl @Inject constructor(private val apiService: ApiService): CompleteStatusRepo{
    override suspend fun getCompleteStatus(): Flow<BaseResult<CompleteStatusEntity, WrappedListResponse<CompleteStatusResponse>>> {
        return flow {
            val response= apiService.getCompleteStatus()
        if (response.isSuccessful) {
            val completeStatusList = ArrayList<CompleteStatusEntity.CompleteStatus>()
            apiService.getCompleteStatus().body()?.data?.forEach {
                completeStatusList.add(CompleteStatusEntity.CompleteStatus(it.id, it.code, it.description,it.type))
            }
            emit(BaseResult.Success(CompleteStatusEntity(completeStatusList)))
        }else{
            val type = object : TypeToken<WrappedListResponse<CompleteStatusResponse>>(){}.type
            val error : WrappedListResponse<CompleteStatusResponse> =
                Gson().fromJson(response.errorBody()?.charStream(),type)
            error.status= response.code()
            emit(BaseResult.Error(error))
            }
        }
    }
}