package com.silkysys.driver.domain.deliverySheet.showOneSheet.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.deliverySheet.showOneSheet.dto.ShowSheetResponse
import com.silkysys.driver.domain.deliverySheet.showOneSheet.ShowSheetRepo
import com.silkysys.driver.domain.deliverySheet.showOneSheet.entity.ShowSheetEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 7/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ShowSheetUseCase @Inject constructor(private val showSheetRepo: ShowSheetRepo) {
    suspend fun showSheet(code: String): Flow<BaseResult<ShowSheetEntity, WrappedResponse<ShowSheetResponse>>>{
        return showSheetRepo.showSheet(code)
    }
}