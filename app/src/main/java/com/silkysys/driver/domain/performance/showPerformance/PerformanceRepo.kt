package com.silkysys.driver.domain.performance.showPerformance

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.performance.showPerformance.dto.PerformanceResponse
import com.silkysys.driver.domain.performance.showPerformance.entity.PerformanceEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 10/4/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface PerformanceRepo {
    suspend fun getPerformance(): Flow<BaseResult<PerformanceEntity,WrappedResponse<PerformanceResponse>>>
}