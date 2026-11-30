package com.silkysys.driver.domain.deliverySheet.assignSheet

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.deliverySheet.assignSheet.dto.AssignSheetRequest
import com.silkysys.driver.data.deliverySheet.assignSheet.dto.AssignSheetResponse
import com.silkysys.driver.domain.deliverySheet.assignSheet.entity.AssignSheetEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 7/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface AssignSheetRepo {
    suspend fun assignSheet(assignSheetRequest: AssignSheetRequest):
            Flow<BaseResult<AssignSheetEntity,WrappedResponse<AssignSheetResponse>>>
}