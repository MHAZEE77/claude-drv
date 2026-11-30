package com.silkysys.driver.domain.tasks.allTasks

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.allTasks.dto.GetTasksResponse
import com.silkysys.driver.domain.tasks.allTasks.entity.GetTasksEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 8/7/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface GetTasksRepo {
    suspend fun getTasks(): Flow<BaseResult<GetTasksEntity, WrappedResponse<GetTasksResponse>>>
}