package com.silkysys.driver.data.tasks.taskArrival

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.taskArrival.dto.TaskArrivalRequest
import com.silkysys.driver.data.tasks.taskArrival.dto.TaskArrivalResponse
import com.silkysys.driver.domain.tasks.startTask.entity.StartTaskEntity
import com.silkysys.driver.domain.tasks.taskArrival.TaskArrivalRepo
import com.silkysys.driver.domain.tasks.taskArrival.entity.TaskArrivalEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class TaskArrivalRepoImpl @Inject constructor(private val apiService: ApiService) :
    TaskArrivalRepo {
    override suspend fun taskArrival(
        taskId: Int,
        taskArrivalRequest: TaskArrivalRequest
    ): Flow<BaseResult<TaskArrivalEntity, WrappedResponse<TaskArrivalResponse>>> {
        return flow {
            val response = apiService.taskArrival(taskId, taskArrivalRequest)
            if (response.isSuccessful) {
                val data = response.body()?.data
                val taskArrivalEntity =
                    TaskArrivalEntity(
                        id = data!!.id,
                        message = response.body()!!.message,
                        duration = data.duration,
                        code = data.code,
                        distance = data.distance,
                        distance_Unit = data.distance_unit,
                        estimateDistance = data.estimateDistance,
                        price = data.price,
                        piecesCount = data.piecesCount,
                        destination = StartTaskEntity.Destination(
                            address = data.destination!!.address,
                            lng = data.destination.lng,
                            lat = data.destination.lat!!
                        ),
                        source = StartTaskEntity.Source(
                            address = data.source!!.address,
                            lng = data.source.lng,
                            lat = data.source.lat!!
                        ),
                        currentLocation = StartTaskEntity.CurrentLocation(
                            address = data.currentLocation!!.address,
                            lng = data.currentLocation.lng,
                            lat = data.currentLocation.lat!!
                        )
                    )
                emit(BaseResult.Success(taskArrivalEntity))
            } else {
                val type = object : TypeToken<WrappedResponse<TaskArrivalResponse>>() {}.type
                val error: WrappedResponse<TaskArrivalResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(), type)
                error.status = response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}