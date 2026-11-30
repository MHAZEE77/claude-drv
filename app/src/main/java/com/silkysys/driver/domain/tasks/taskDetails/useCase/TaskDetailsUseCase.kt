package com.silkysys.driver.domain.tasks.taskDetails.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.taskDetails.dto.TaskDetailsResponse
import com.silkysys.driver.domain.tasks.taskDetails.TaskDetailsRepo
import com.silkysys.driver.domain.tasks.taskDetails.entity.TaskDetailsEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class TaskDetailsUseCase @Inject constructor(private val taskDetailsRepo: TaskDetailsRepo){
    suspend fun getTaskDetails(taskId: Int): Flow<BaseResult<TaskDetailsEntity, WrappedResponse<TaskDetailsResponse>>>{
        return taskDetailsRepo.getTaskDetails(taskId)
    }
}