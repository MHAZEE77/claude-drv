package com.silkysys.driver.data.tasks.getOrderDetails

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.getOrderDetails.dto.GetOrderDetailsResponse
import com.silkysys.driver.domain.tasks.getOrderDetails.GetOrderDetailsRepo
import com.silkysys.driver.domain.tasks.getOrderDetails.entity.GetOrderDetailsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/14/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class GetOrderDetailsRepoImpl @Inject constructor(private val apiService: ApiService) :
    GetOrderDetailsRepo {
    override suspend fun getOrderDetails(taskId: Int,lat: Double,lng: Double):
            Flow<BaseResult<GetOrderDetailsEntity, WrappedResponse<GetOrderDetailsResponse>>> {
        return flow {
            val response= apiService.getOrderDetails(taskId,lat,lng)
            if (response.isSuccessful){
                val orderResponse= response.body()?.data
                val orderDetailsEntity= GetOrderDetailsEntity(
                    orderResponse!!.id,orderResponse.code,orderResponse.distance,orderResponse.distanceUnit,orderResponse.time,
                    GetOrderDetailsEntity.CustomerLocation(orderResponse.customerLocation.address),orderResponse.startTime,orderResponse.endTime,orderResponse.phone,
                    orderResponse.status,orderResponse.customerName,orderResponse.packagesCount,orderResponse.rates,
                    orderResponse.packages.map {
                        GetOrderDetailsEntity.Packages(
                            it.id, it.code, it.weight, it.length,
                            it.width, it.height, it.category, it.unit, it.shipment, it.isLoaded,
                            it.items.map {
                                GetOrderDetailsEntity.Packages.Items(it.name, it.quantity)
                            })

                    },
                    orderResponse.amount
                )
                emit(BaseResult.Success(orderDetailsEntity))
            } else {
                val type = object : TypeToken<WrappedResponse<GetOrderDetailsResponse>>() {}.type
                val error: WrappedResponse<GetOrderDetailsResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(), type)
                error.status = response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}