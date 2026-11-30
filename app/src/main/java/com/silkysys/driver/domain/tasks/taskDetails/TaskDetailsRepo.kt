package com.silkysys.driver.domain.tasks.taskDetails

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.taskDetails.dto.TaskDetailsResponse
import com.silkysys.driver.domain.tasks.taskDetails.entity.TaskDetailsEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 8/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface TaskDetailsRepo {
    suspend fun getTaskDetails(taskId: Int): Flow<BaseResult<TaskDetailsEntity, WrappedResponse<TaskDetailsResponse>>>
}