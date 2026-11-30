package com.silkysys.driver.domain.tasks.cancelReasons

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.tasks.cancelReasons.dto.CancelReasonsResponse
import com.silkysys.driver.domain.tasks.cancelReasons.entity.CancelReasonsEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface CancelReasonsRepo {
    suspend fun cancelReasons(): Flow<BaseResult<CancelReasonsEntity,WrappedListResponse<CancelReasonsResponse>>>
}