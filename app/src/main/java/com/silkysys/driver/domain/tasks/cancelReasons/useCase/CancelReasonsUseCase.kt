package com.silkysys.driver.domain.tasks.cancelReasons.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.tasks.cancelReasons.dto.CancelReasonsResponse
import com.silkysys.driver.domain.tasks.cancelReasons.CancelReasonsRepo
import com.silkysys.driver.domain.tasks.cancelReasons.entity.CancelReasonsEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class CancelReasonsUseCase @Inject constructor(private val cancelReasonsRepo: CancelReasonsRepo) {
    suspend fun cancelReasons(): Flow<BaseResult<CancelReasonsEntity,WrappedListResponse<CancelReasonsResponse>>>{
        return cancelReasonsRepo.cancelReasons()
    }
}