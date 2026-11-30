package com.silkysys.driver.domain.tasks.completeStatus.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.tasks.completeStatus.dto.CompleteStatusResponse
import com.silkysys.driver.domain.tasks.completeStatus.CompleteStatusRepo
import com.silkysys.driver.domain.tasks.completeStatus.entity.CompleteStatusEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/29/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class CompleteStatusUseCase @Inject constructor(private val completeStatusRepo: CompleteStatusRepo){
    suspend fun getCompleteStatus(): Flow<BaseResult<CompleteStatusEntity, WrappedListResponse<CompleteStatusResponse>>>{
        return completeStatusRepo.getCompleteStatus()
    }
}