package com.silkysys.driver.domain.tasks.taskArrival

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.taskArrival.dto.TaskArrivalRequest
import com.silkysys.driver.data.tasks.taskArrival.dto.TaskArrivalResponse
import com.silkysys.driver.domain.tasks.taskArrival.entity.TaskArrivalEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface TaskArrivalRepo {
    suspend fun taskArrival(taskId: Int, taskArrivalRequest: TaskArrivalRequest):
            Flow<BaseResult<TaskArrivalEntity,WrappedResponse<TaskArrivalResponse>>>
}