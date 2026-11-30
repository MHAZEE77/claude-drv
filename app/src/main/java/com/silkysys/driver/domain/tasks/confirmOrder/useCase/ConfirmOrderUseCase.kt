package com.silkysys.driver.domain.tasks.confirmOrder.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.confirmOrder.dto.ConfirmOrderRequest
import com.silkysys.driver.data.tasks.confirmOrder.dto.ConfirmOrderResponse
import com.silkysys.driver.domain.tasks.confirmOrder.ConfirmOrderRepo
import com.silkysys.driver.domain.tasks.confirmOrder.entity.ConfirmOrderEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/20/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ConfirmOrderUseCase @Inject constructor(private val confirmOrderRepo: ConfirmOrderRepo) {
    suspend fun confirmOrder(confirmOrderRequest: ConfirmOrderRequest):
            Flow<BaseResult<ConfirmOrderEntity, WrappedResponse<ConfirmOrderResponse>>>{
            return confirmOrderRepo.confirmOrder(confirmOrderRequest)
    }

}