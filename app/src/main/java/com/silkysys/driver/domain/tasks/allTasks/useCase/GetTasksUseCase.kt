package com.silkysys.driver.domain.tasks.allTasks.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.allTasks.dto.GetTasksResponse
import com.silkysys.driver.domain.tasks.allTasks.GetTasksRepo
import com.silkysys.driver.domain.tasks.allTasks.entity.GetTasksEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/7/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class GetTasksUseCase @Inject constructor(private val getTasksRepo: GetTasksRepo) {
    suspend fun getTasks(): Flow<BaseResult<GetTasksEntity,WrappedResponse<GetTasksResponse>>>{
        return getTasksRepo.getTasks()
    }
}