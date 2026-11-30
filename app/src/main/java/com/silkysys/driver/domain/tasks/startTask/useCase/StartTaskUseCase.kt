package com.silkysys.driver.domain.tasks.startTask.useCase

import com.silkysys.driver.data.tasks.startTask.dto.StartTaskRequest
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.startTask.dto.StartTaskResponse
import com.silkysys.driver.domain.tasks.startTask.StartTaskRepo
import com.silkysys.driver.domain.tasks.startTask.entity.StartTaskEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class StartTaskUseCase @Inject constructor(private val startTaskRepo: StartTaskRepo) {
    suspend fun startTask(taskId: Int,startTaskRequest: StartTaskRequest):
            Flow<BaseResult<StartTaskEntity,WrappedResponse<StartTaskResponse>>>{
        return startTaskRepo.startTask(taskId,startTaskRequest)
    }
}