package com.silkysys.driver.data.deliverySheet.confirmSheet

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.deliverySheet.confirmSheet.dto.ConfirmSheetRequest
import com.silkysys.driver.data.deliverySheet.confirmSheet.dto.ConfirmSheetResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.deliverySheet.confirmSheet.ConfirmSheetRepo
import com.silkysys.driver.domain.deliverySheet.confirmSheet.entity.ConfirmSheetEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 7/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ConfirmSheetRepoImpl @Inject constructor(private val apiService: ApiService) : ConfirmSheetRepo{
    override suspend fun confirmSheet(code: String, piecesCodes: MutableSet<String>)
            : Flow<BaseResult<ConfirmSheetEntity, WrappedResponse<ConfirmSheetResponse>>> {
        return flow {
                val response= apiService.confirmSheet(ConfirmSheetRequest(code,piecesCodes))
            if (response.isSuccessful){
                val message= response.body()?.message
                emit(BaseResult.Success(ConfirmSheetEntity(message!!)))
            }else{
                val type= object : TypeToken<WrappedResponse<ConfirmSheetResponse>>(){}.type
                val error: WrappedResponse<ConfirmSheetResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}