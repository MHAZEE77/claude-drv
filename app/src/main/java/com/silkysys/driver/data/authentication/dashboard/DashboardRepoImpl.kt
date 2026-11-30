package com.silkysys.driver.data.authentication.dashboard

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.authentication.dashboard.dto.DashboardResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.dashboard.DashboardRepo
import com.silkysys.driver.domain.authentication.dashboard.entity.DashboardEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 10/22/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class DashboardRepoImpl @Inject constructor(private val apiService: ApiService): DashboardRepo{
    override suspend fun showDashboard(): Flow<BaseResult<DashboardEntity, WrappedResponse<DashboardResponse>>> {
        return flow {
            val response = apiService.showDashboardDetails()
            if (response.isSuccessful){
                val dashboardResponse= response.body()?.data
                // driver data
                val driver= DashboardEntity.Info.Driver(
                    dashboardResponse?.info?.driver?.name,
                    dashboardResponse?.info?.driver?.image,
                    dashboardResponse?.info?.driver?.isAvailable
                )
                // vehicle data
                val vehicle = dashboardResponse?.info?.vehicle?.let { vehicle ->
                    DashboardEntity.Info.Vehicle(
                        vehicle.name?: "",
                        vehicle.model?:"",
                        vehicle.pedometer?:""
                    )
                }
                //statistics data
                val statistics= DashboardEntity.Statistics(
                    dashboardResponse?.statistics?.total_orders,
                    dashboardResponse?.statistics?.total_trips,
                    dashboardResponse?.statistics?.total_issues,
                    dashboardResponse?.statistics?.total_coh,
                )
                // all tasks data
                val tasks= ArrayList<DashboardEntity.Tasks>()
                dashboardResponse?.todayTasks?.forEach {
                    tasks.add(
                        DashboardEntity.Tasks(
                        it.id,it.type,it.status,
                        it.pickup_address,it.delivery_address,it.full_name,it.cost,
                            it.distanceUnit,it.estimateTime,it.estimateDistance,
                            it.timeUnit,it.count
                    ))
                }
                val dashboardEntity= DashboardEntity(DashboardEntity.Info(driver,vehicle),statistics,tasks)
                emit(BaseResult.Success(dashboardEntity))
            }else{
                val type =object : TypeToken<WrappedResponse<DashboardResponse>>(){}.type
                val error : WrappedResponse<DashboardResponse> =
                Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }

}