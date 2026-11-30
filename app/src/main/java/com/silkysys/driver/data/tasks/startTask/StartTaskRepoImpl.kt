package com.silkysys.driver.data.tasks.startTask

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.startTask.dto.StartTaskRequest
import com.silkysys.driver.data.tasks.startTask.dto.StartTaskResponse
import com.silkysys.driver.domain.tasks.startTask.StartTaskRepo
import com.silkysys.driver.domain.tasks.startTask.entity.StartTaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class StartTaskRepoImpl @Inject constructor(private val apiService: ApiService) : StartTaskRepo {
    override suspend fun startTask(
        taskId: Int,
        startTaskRequest: StartTaskRequest
    ): Flow<BaseResult<StartTaskEntity, WrappedResponse<StartTaskResponse>>> {
        return flow {
            val response = apiService.startTask(taskId, startTaskRequest)
            if (response.isSuccessful) {
                val startTrip = response.body()?.data
                val startTaskEntity = StartTaskEntity(
                    id = startTrip?.id,
                    duration = startTrip!!.duration,
                    code = startTrip.code,
                    distance = startTrip.distance,
                    distance_Unit = startTrip.distance_unit,
                    estimateDistance = startTrip.estimateDistance,
                    price = startTrip.price,
                    piecesCount = startTrip.piecesCount,
                    currentLocation = StartTaskEntity.CurrentLocation(
                        address = startTrip.currentLocation!!.address,
                        lng = startTrip.currentLocation.lng,
                        lat = startTrip.currentLocation.lat!!
                    ),
                    source = StartTaskEntity.Source(
                        address = startTrip.source!!.address,
                        lng = startTrip.source.lng,
                        lat = startTrip.source.lat!!
                    ),
                    destination = StartTaskEntity.Destination(
                        address = startTrip.destination!!.address,
                        lng = startTrip.destination.lng,
                        lat = startTrip.destination.lat!!
                    )
                )
                emit(BaseResult.Success(startTaskEntity))
            } else {
                val type = object : TypeToken<WrappedResponse<StartTaskResponse>>() {}.type
                val error: WrappedResponse<StartTaskResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(), type)
                error.status = response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}