package com.silkysys.driver.domain.tasks.cancelSubReasons

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.tasks.cancelSubReasons.dto.CancelSubReasonsResponse
import com.silkysys.driver.domain.tasks.cancelSubReasons.entity.CancelSubReasonsEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface CancelSubReasonsRepo {
    suspend fun cancelSubReasons(reasonId: Int): Flow<BaseResult<CancelSubReasonsEntity,WrappedListResponse<CancelSubReasonsResponse>>>
}