package com.silkysys.driver.domain.tasks.cancelTask

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.cancelTask.dto.CancelTaskRequest
import com.silkysys.driver.data.tasks.cancelTask.dto.CancelTaskResponse
import com.silkysys.driver.domain.tasks.cancelTask.entity.CancelTaskEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 8/15/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface CancelTaskRepo {
    suspend fun cancelTask(taskId: Int, cancelTaskRequest: CancelTaskRequest):
            Flow<BaseResult<CancelTaskEntity,WrappedResponse<CancelTaskResponse>>>
}