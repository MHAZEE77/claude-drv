package com.silkysys.driver.domain.tasks.completeOptions

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.tasks.completeOption.dto.CompleteOptionsResponse
import com.silkysys.driver.domain.tasks.completeOptions.entity.CompleteOptionsEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 8/29/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface CompleteOptionsRepo {
    suspend fun getCompleteOptions(statusId: Int):
            Flow<BaseResult<CompleteOptionsEntity,WrappedListResponse<CompleteOptionsResponse>>>
}