package com.silkysys.driver.data.tasks.rateTask

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.rateTask.dto.RateTaskRequest
import com.silkysys.driver.data.tasks.rateTask.dto.RateTaskResponse
import com.silkysys.driver.domain.tasks.rateTask.RateTaskRepo
import com.silkysys.driver.domain.tasks.rateTask.entity.RateTaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/30/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class RateTaskRepoImpl @Inject constructor(private val apiService: ApiService) : RateTaskRepo {
    override suspend fun submitTaskRate(rateTaskRequest: RateTaskRequest): Flow<BaseResult<RateTaskEntity, WrappedResponse<RateTaskResponse>>> {
        return flow {
            val response= apiService.submitTaskRate(rateTaskRequest)
            if (response.isSuccessful){
                val taskRateTaskEntity= RateTaskEntity(response.body()?.message!!)
                emit(BaseResult.Success(taskRateTaskEntity))
            }else{
                val type= object : TypeToken<WrappedResponse<RateTaskResponse>>(){}.type
                val error: WrappedResponse<RateTaskResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }

    }
}