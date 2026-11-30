package com.silkysys.driver.domain.tasks.cancelSubReasons.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.tasks.cancelSubReasons.dto.CancelSubReasonsResponse
import com.silkysys.driver.domain.tasks.cancelReasons.CancelReasonsRepo
import com.silkysys.driver.domain.tasks.cancelSubReasons.CancelSubReasonsRepo
import com.silkysys.driver.domain.tasks.cancelSubReasons.entity.CancelSubReasonsEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class CancelSubReasonsUseCase @Inject constructor(private val cancelSubReasonsRepo: CancelSubReasonsRepo) {
    suspend fun cancelSubReasons(reasonId: Int):Flow<BaseResult<CancelSubReasonsEntity,WrappedListResponse<CancelSubReasonsResponse>>>{
        return cancelSubReasonsRepo.cancelSubReasons(reasonId)
    }
}