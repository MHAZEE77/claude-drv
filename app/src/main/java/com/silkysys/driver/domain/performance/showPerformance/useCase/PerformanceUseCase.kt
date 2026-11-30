package com.silkysys.driver.domain.performance.showPerformance.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.performance.showPerformance.dto.PerformanceResponse
import com.silkysys.driver.domain.performance.showPerformance.PerformanceRepo
import com.silkysys.driver.domain.performance.showPerformance.entity.PerformanceEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 10/4/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class PerformanceUseCase @Inject constructor(private val performanceRepo: PerformanceRepo) {
    suspend fun getPerformance(): Flow<BaseResult<PerformanceEntity,WrappedResponse<PerformanceResponse>>>{
        return performanceRepo.getPerformance()
    }
}