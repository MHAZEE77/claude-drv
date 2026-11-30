package com.silkysys.driver.domain.tasks.rateTask.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.rateTask.dto.RateTaskRequest
import com.silkysys.driver.data.tasks.rateTask.dto.RateTaskResponse
import com.silkysys.driver.domain.tasks.rateTask.RateTaskRepo
import com.silkysys.driver.domain.tasks.rateTask.entity.RateTaskEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/30/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class RateTaskUseCase @Inject constructor(private val rateTaskRepo: RateTaskRepo){
    suspend fun submitTaskRate(rateTaskRequest: RateTaskRequest):
            Flow<BaseResult<RateTaskEntity, WrappedResponse<RateTaskResponse>>>{
        return rateTaskRepo.submitTaskRate(rateTaskRequest)
    }
}