package com.silkysys.driver.data.performance.showPerformance

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.performance.showPerformance.dto.PerformanceResponse
import com.silkysys.driver.domain.performance.showPerformance.PerformanceRepo
import com.silkysys.driver.domain.performance.showPerformance.entity.PerformanceEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
/**
 *
 * Created by: Mahmoud Ibrahim on 10/4/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

class PerformanceRepoImpl @Inject constructor(private val apiService: ApiService): PerformanceRepo{
    override suspend fun getPerformance(): Flow<BaseResult<PerformanceEntity, WrappedResponse<PerformanceResponse>>> {
        return flow {
            val response= apiService.getPerformance()
            if (response.isSuccessful){
                val performanceResponse= response.body()?.data;
                val performanceEntity= PerformanceEntity(
                    performanceResponse?.tasksCount!!,PerformanceEntity.Tasks(
                        performanceResponse.tasks.completed,
                        performanceResponse.tasks.canceled,
                        performanceResponse.tasks.arrived,
                        performanceResponse.tasks.started,
                        performanceResponse.tasks.assigned,
                        performanceResponse.tasks.unassigned
                    ),PerformanceEntity.Payment(
                        performanceResponse.payment.pos,
                        performanceResponse.payment.cod
                    ))
                emit(BaseResult.Success(performanceEntity))
            }else{
                val type= object : TypeToken<WrappedResponse<PerformanceResponse>>(){}.type
                val error: WrappedResponse<PerformanceResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                emit(BaseResult.Error(error))
            }
        }
    }
}