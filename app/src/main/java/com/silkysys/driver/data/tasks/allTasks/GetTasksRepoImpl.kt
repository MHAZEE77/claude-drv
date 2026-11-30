package com.silkysys.driver.data.tasks.allTasks

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.allTasks.dto.GetTasksResponse
import com.silkysys.driver.domain.tasks.allTasks.GetTasksRepo
import com.silkysys.driver.domain.tasks.allTasks.entity.GetTasksEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/7/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

class GetTasksRepoImpl @Inject constructor(private val apiService: ApiService) : GetTasksRepo {
    override suspend fun getTasks(): Flow<BaseResult<GetTasksEntity, WrappedResponse<GetTasksResponse>>> {
        return flow {
            val response = apiService.getAllTasks()
            if (response.isSuccessful) {
                val responseData = response.body()?.data

                // Map open tasks
                val openTasksList = responseData?.openTasks?.map { openTask ->
                    GetTasksEntity.OpenTasks(tripId = openTask.tripId,slot = openTask.slot,date = openTask.date,
                        code = openTask.code,status = openTask.status,orders = openTask.orders.map { order ->
                            GetTasksEntity.TripOrdersEntity(id = order.id,code = order.code,fullName = order.fullName,
                                piecesCount = order.piecesCount,status = order.status,type = order.type,pickupAddress = order.pickupAddress,
                                deliveryAddress = order.deliveryAddress,startTime = order.startTime,startDate = order.startDate,
                                endTime = order.endTime,endDate = order.endDate,codAmount = order.codAmount
                            )
                        }
                    )
                } ?: emptyList()
                // Map completed tasks
                val completedTasksList = responseData?.completedList?.map { completedTask ->
                    GetTasksEntity.CompletedTasks(
                        tripId = completedTask.tripId,slot = completedTask.slot,date = completedTask.date,
                        code = completedTask.code,status = completedTask.status,orders = completedTask.orders.map { order ->
                            GetTasksEntity.TripOrdersEntity(
                                id = order.id,code = order.code,fullName = order.fullName,piecesCount = order.piecesCount,
                                status = order.status,type = order.type,pickupAddress = order.pickupAddress,
                                deliveryAddress = order.deliveryAddress,startTime = order.startTime,startDate = order.startDate,
                                endTime = order.endTime,endDate = order.endDate,codAmount = order.codAmount
                            )
                        }
                    )
                } ?: emptyList()
                // Map canceled tasks
                val canceledTasksList = responseData?.canceledList?.map { canceledTask ->
                    GetTasksEntity.CanceledTasks(
                        tripId = canceledTask.tripId,slot = canceledTask.slot,date = canceledTask.date,
                        code = canceledTask.code,status = canceledTask.status,orders = canceledTask.orders.map { order ->
                            GetTasksEntity.TripOrdersEntity(
                                id = order.id,code = order.code,fullName = order.fullName,piecesCount = order.piecesCount,
                                status = order.status,type = order.type,pickupAddress = order.pickupAddress,
                                deliveryAddress = order.deliveryAddress,startTime = order.startTime,startDate = order.startDate,
                                endTime = order.endTime,endDate = order.endDate,codAmount = order.codAmount
                            )
                        }
                    )
                } ?: emptyList()

                emit(BaseResult.Success(GetTasksEntity(openTasksList, completedTasksList,canceledTasksList)))
            } else {
                val type = object : TypeToken<WrappedResponse<GetTasksResponse>>() {}.type
                val error: WrappedResponse<GetTasksResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(), type)
                error.status = response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}