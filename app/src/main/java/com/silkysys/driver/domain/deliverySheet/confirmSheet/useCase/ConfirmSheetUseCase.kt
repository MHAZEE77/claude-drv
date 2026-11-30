package com.silkysys.driver.domain.deliverySheet.confirmSheet.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.deliverySheet.confirmSheet.dto.ConfirmSheetResponse
import com.silkysys.driver.domain.deliverySheet.confirmSheet.ConfirmSheetRepo
import com.silkysys.driver.domain.deliverySheet.confirmSheet.entity.ConfirmSheetEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 7/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ConfirmSheetUseCase @Inject constructor(private val confirmSheetRepo: ConfirmSheetRepo){
    suspend fun confirmSheet(code: String, piecesCodes: MutableSet<String>)
            : Flow<BaseResult<ConfirmSheetEntity, WrappedResponse<ConfirmSheetResponse>>> {
            return confirmSheetRepo.confirmSheet(code,piecesCodes)
    }
}