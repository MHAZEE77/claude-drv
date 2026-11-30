package com.silkysys.driver.domain.tasks.startTask

import com.silkysys.driver.data.tasks.startTask.dto.StartTaskRequest
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.startTask.dto.StartTaskResponse
import com.silkysys.driver.domain.tasks.startTask.entity.StartTaskEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface StartTaskRepo {
    suspend fun startTask(taskId: Int, startTaskRequest: StartTaskRequest):
            Flow<BaseResult<StartTaskEntity, WrappedResponse<StartTaskResponse>>>
}