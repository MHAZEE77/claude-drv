package com.silkysys.driver.data.tasks.confirmOrder

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.completeTask.dto.CompleteTaskResponse
import com.silkysys.driver.data.tasks.confirmOrder.dto.ConfirmOrderRequest
import com.silkysys.driver.data.tasks.confirmOrder.dto.ConfirmOrderResponse
import com.silkysys.driver.domain.tasks.confirmOrder.ConfirmOrderRepo
import com.silkysys.driver.domain.tasks.confirmOrder.entity.ConfirmOrderEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/20/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ConfirmOrderRepoImpl @Inject constructor(private val apiService: ApiService): ConfirmOrderRepo{
    override suspend fun confirmOrder(confirmOrderRequest: ConfirmOrderRequest): Flow<BaseResult<ConfirmOrderEntity, WrappedResponse<ConfirmOrderResponse>>> {
        return flow {
            val response= apiService.confirmOrder(confirmOrderRequest)
            if (response.isSuccessful){
                val message= ConfirmOrderEntity(response.body()!!.message)
                emit(BaseResult.Success(message))
            }else{
                val type= object : TypeToken<WrappedResponse<ConfirmOrderResponse>>(){}.type
                val error : WrappedResponse<ConfirmOrderResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))            }
        }
    }
}