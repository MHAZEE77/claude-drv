package com.silkysys.driver.domain.deliverySheet.confirmSheet

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.deliverySheet.confirmSheet.dto.ConfirmSheetResponse
import com.silkysys.driver.domain.deliverySheet.confirmSheet.entity.ConfirmSheetEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 7/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface ConfirmSheetRepo {
    suspend fun confirmSheet(code: String, piecesCodes: MutableSet<String>)
            : Flow<BaseResult<ConfirmSheetEntity,WrappedResponse<ConfirmSheetResponse>>>
}