package com.silkysys.driver.data.deliverySheet.assignSheet

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.deliverySheet.assignSheet.dto.AssignSheetRequest
import com.silkysys.driver.data.deliverySheet.assignSheet.dto.AssignSheetResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.deliverySheet.assignSheet.AssignSheetRepo
import com.silkysys.driver.domain.deliverySheet.assignSheet.entity.AssignSheetEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 7/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class AssignSheetRepoImpl @Inject constructor(private val apiService: ApiService): AssignSheetRepo {
    override suspend fun assignSheet(assignSheetRequest: AssignSheetRequest):
            Flow<BaseResult<AssignSheetEntity,WrappedResponse<AssignSheetResponse>>> {
        return flow{
            val response= apiService.assignSheet(assignSheetRequest)
            if (response.isSuccessful){
                val message = response.body()?.message
                emit(BaseResult.Success(AssignSheetEntity(message!!)))
            }else{
                val type= object : TypeToken<WrappedResponse<AssignSheetResponse>>(){}.type
                val error: WrappedResponse<AssignSheetResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}