package com.silkysys.driver.data.tasks.taskDetails

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.taskDetails.dto.TaskDetailsResponse
import com.silkysys.driver.domain.tasks.taskDetails.TaskDetailsRepo
import com.silkysys.driver.domain.tasks.taskDetails.entity.TaskDetailsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

class TaskDetailsRepoImpl @Inject constructor(private val apiService: ApiService): TaskDetailsRepo {
    override suspend fun getTaskDetails(taskId: Int): Flow<BaseResult<TaskDetailsEntity, WrappedResponse<TaskDetailsResponse>>> {
        return flow {
            val response= apiService.getTaskDetails(taskId)
            if (response.isSuccessful){
                val task= response.body()?.data
                val pieces= ArrayList<String>()
                task?.pieces?.forEach {
                    pieces.add(it.pieceCode!!)
                }
                    val taskDetails= TaskDetailsEntity(task!!.id,task.fullName,task.piecesCount,task.status,task.type,
                    task.pickupAddress,task.deliveryAddress,task.startTime,task.startDate,task.endTime,
                        task.endDate,task.codAmount,task.code,task.phone,pieces)
                emit(BaseResult.Success(taskDetails))
            }else{
                    val type= object : TypeToken<WrappedResponse<TaskDetailsResponse>>(){}.type
                    val error: WrappedResponse<TaskDetailsResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                    error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}