package com.silkysys.driver.domain.tasks.completeOptions.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.tasks.completeOption.dto.CompleteOptionsResponse
import com.silkysys.driver.domain.tasks.completeOptions.CompleteOptionsRepo
import com.silkysys.driver.domain.tasks.completeOptions.entity.CompleteOptionsEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/29/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class CompleteOptionsUseCase @Inject constructor(private val completeOptionsRepo: CompleteOptionsRepo) {
    suspend fun getCompleteOptions(statusId: Int): Flow<BaseResult<CompleteOptionsEntity, WrappedListResponse<CompleteOptionsResponse>>>{
        return completeOptionsRepo.getCompleteOptions(statusId)
    }
}