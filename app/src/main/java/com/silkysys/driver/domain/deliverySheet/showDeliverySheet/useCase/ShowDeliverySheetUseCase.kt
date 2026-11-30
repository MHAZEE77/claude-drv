package com.silkysys.driver.domain.deliverySheet.showDeliverySheet.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.deliverySheet.showDeliverySheet.dto.GetDeliverySheetResponse
import com.silkysys.driver.domain.deliverySheet.showDeliverySheet.ShowDeliverySheetRepo
import com.silkysys.driver.domain.deliverySheet.showDeliverySheet.entity.ShowDeliverySheetEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 7/17/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

class ShowDeliverySheetUseCase(private val showDeliverySheetRepo: ShowDeliverySheetRepo) {
    suspend fun getDeliverySheet(): Flow<BaseResult<ShowDeliverySheetEntity,WrappedResponse<GetDeliverySheetResponse>>>{
        return showDeliverySheetRepo.getDeliverySheet()
    }
}