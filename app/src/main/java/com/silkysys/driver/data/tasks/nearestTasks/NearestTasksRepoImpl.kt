package com.silkysys.driver.data.tasks.nearestTasks

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.nearestTasks.dto.NearestTasksResponse
import com.silkysys.driver.domain.tasks.nearestTasks.NearestTasksRepo
import com.silkysys.driver.domain.tasks.nearestTasks.entity.NearestTasksEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
/**
 *
 * Created by: Mahmoud Ibrahim on 9/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class NearestTasksRepoImpl @Inject constructor(private val apiService: ApiService): NearestTasksRepo{
    override suspend fun getNearestTasks(  lat: Double,
                                           lng: Double): Flow<BaseResult<NearestTasksEntity, WrappedResponse<NearestTasksResponse>>> {
    return flow {
        val response= apiService.getNearestTasks(lat,lng)
        val trips = ArrayList<NearestTasksEntity.Trips>()
        if (response.isSuccessful){
                response.body()?.data?.allTrips?.forEach { it ->
                    trips.add(NearestTasksEntity.Trips(it.id,it.code,it.status,it.departureTime
                    ,it.endTime,it.totalOrders, it.orders.map {
                            NearestTasksEntity.Trips.Orders(id =it.id ,it.code,it.quantity,it.codAmount
                                ,it.status,it.deliveryAddress,it.latitude,
                                it.longitude,it.estmiatedDeliveryTime,it.estimatedDeliveryDistance
                            )}))
                }
            val nearestTasksEntity= NearestTasksEntity(
                response.body()!!.data!!.canStart,trips)
            emit(BaseResult.Success(nearestTasksEntity))
        }else{
            val type= object : TypeToken<WrappedResponse<NearestTasksResponse>>(){}.type
            val error: WrappedResponse<NearestTasksResponse> =
                Gson().fromJson(response.errorBody()?.charStream(),type)
            error.status = response.code()
            emit(BaseResult.Error(error))
            }
        }
    }
}