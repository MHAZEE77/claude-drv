package com.silkysys.driver.data.tasks.sortOrder

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.sortOrder.dto.SortOrderResponse
import com.silkysys.driver.domain.tasks.sortOrder.SortOrderRepo
import com.silkysys.driver.domain.tasks.sortOrder.entity.SortOrderEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class SortOrderRepoImpl @Inject constructor(private val apiService: ApiService) : SortOrderRepo {
    override suspend fun getSortedOrder(
        taskId: Int,
        lat: Double,
        lng: Double
    ): Flow<BaseResult<SortOrderEntity, WrappedResponse<SortOrderResponse>>> {
        return flow {
            val response = apiService.getSortedOrder(taskId, lat, lng)
            if (response.isSuccessful) {
                val sortedOrder = response.body()?.data
                val sortedOrderListEntity = SortOrderEntity(
                    id = sortedOrder?.id,
                    totalPackages = sortedOrder?.totalPackages,
                    totalOrders = sortedOrder?.totalOrders,
                    code = sortedOrder?.code,
                    dateAndSlot = sortedOrder?.dateAndSlot,
                    startTime = sortedOrder?.departureTime,
                    status = sortedOrder?.status,
                    orders = sortedOrder?.orders?.map {
                        SortOrderEntity.OrderItem(
                            orderId = it!!.id,
                            deliveryAddress = it.deliveryAddress,
                            code = it.code,
                            quantity = it.quantity,
                            latitude = it.latitude,
                            longitude = it.longitude,
                            estimatedDeliveryDistance = it.estimatedDeliveryDistance,
                            estmiatedDeliveryTime = it.estmiatedDeliveryTime,
                            codAmount = it.codAmount
                        )
                    }

                )
                emit(BaseResult.Success(sortedOrderListEntity))


            } else {
                val type = object : TypeToken<WrappedResponse<SortOrderResponse>>() {}.type
                val error: WrappedResponse<SortOrderResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(), type)
                emit(BaseResult.Error(error))
            }
        }
    }
}