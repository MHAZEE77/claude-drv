package com.silkysys.driver.domain.deliverySheet.showDeliverySheet

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.deliverySheet.showDeliverySheet.dto.GetDeliverySheetResponse
import com.silkysys.driver.domain.deliverySheet.showDeliverySheet.entity.ShowDeliverySheetEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 7/17/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface ShowDeliverySheetRepo {
    suspend fun getDeliverySheet(): Flow<BaseResult<ShowDeliverySheetEntity,WrappedResponse<GetDeliverySheetResponse>>>
}