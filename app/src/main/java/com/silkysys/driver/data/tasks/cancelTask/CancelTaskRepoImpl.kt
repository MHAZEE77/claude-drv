package com.silkysys.driver.data.tasks.cancelTask

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.cancelTask.dto.CancelTaskRequest
import com.silkysys.driver.data.tasks.cancelTask.dto.CancelTaskResponse
import com.silkysys.driver.domain.tasks.cancelTask.CancelTaskRepo
import com.silkysys.driver.domain.tasks.cancelTask.entity.CancelTaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/15/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class CancelTaskRepoImpl @Inject constructor(private val apiService: ApiService): CancelTaskRepo{
    override suspend fun cancelTask(
        taskId: Int,
        cancelTaskRequest: CancelTaskRequest
    ): Flow<BaseResult<CancelTaskEntity, WrappedResponse<CancelTaskResponse>>> {
        return flow {
            val response= apiService.cancelTask(taskId,cancelTaskRequest)
            if (response.isSuccessful){
                val cancelTaskEntity= CancelTaskEntity(
                    response.body()?.data!!.tripId,
                    response.body()?.message!!)
                emit(BaseResult.Success(cancelTaskEntity))
            }else{
                val type= object : TypeToken<WrappedResponse<CancelTaskResponse>>(){}.type
                val error: WrappedResponse<CancelTaskResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}