package com.silkysys.driver.domain.tasks.cancelTask.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.cancelTask.dto.CancelTaskRequest
import com.silkysys.driver.data.tasks.cancelTask.dto.CancelTaskResponse
import com.silkysys.driver.domain.tasks.cancelTask.CancelTaskRepo
import com.silkysys.driver.domain.tasks.cancelTask.entity.CancelTaskEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/15/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class CancelTaskUseCase @Inject constructor(private val cancelTaskRepo: CancelTaskRepo){
    suspend fun cancelTask(taskId: Int,cancelTaskRequest: CancelTaskRequest):
            Flow<BaseResult<CancelTaskEntity, WrappedResponse<CancelTaskResponse>>>{

                return cancelTaskRepo.cancelTask(taskId,cancelTaskRequest)
    }
}