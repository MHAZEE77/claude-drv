package com.silkysys.driver.data.deliverySheet.showDeliverySheet

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.deliverySheet.showDeliverySheet.dto.GetDeliverySheetResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.deliverySheet.showDeliverySheet.ShowDeliverySheetRepo
import com.silkysys.driver.domain.deliverySheet.showDeliverySheet.entity.ShowDeliverySheetEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 *
 * Created by: Mahmoud Ibrahim on 7/17/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ShowDeliverySheetRepoImpl(private val apiService: ApiService) :ShowDeliverySheetRepo{
    override suspend fun getDeliverySheet():
            Flow<BaseResult<ShowDeliverySheetEntity, WrappedResponse<GetDeliverySheetResponse>>> {
            return flow {
                val result = apiService.getDeliverySheet()
                if (result.isSuccessful) {
                    val response = apiService.getDeliverySheet().body()?.data
                    val canAccept = response?.canAccept
                    val pending = ArrayList<ShowDeliverySheetEntity.Pending>()
                    val assigned = ArrayList<ShowDeliverySheetEntity.Assigned>()
                    val confirmed = ArrayList<ShowDeliverySheetEntity.Confirmed>()
                    response?.pending?.forEach {
                        pending.add(ShowDeliverySheetEntity.Pending(it.id,it.code,it.pieces,it.status,it.created_at))
                    }
                    response?.assigned?.forEach { assigned.add(
                            ShowDeliverySheetEntity.Assigned(it.id,it.code,it.pieces,it.status,it.created_at))
                    }
                    response?.confirmed?.forEach {
                        confirmed.add(
                            ShowDeliverySheetEntity.Confirmed(it.id,it.code,it.pieces,it.status,it.created_at))
                     }
                    val deliverySheetEntity =
                        ShowDeliverySheetEntity(pending, assigned, confirmed, canAccept)
                    emit(BaseResult.Success(deliverySheetEntity))
                }else{
                    val type= object :TypeToken<WrappedResponse<GetDeliverySheetResponse>> (){}.type
                    val error : WrappedResponse<GetDeliverySheetResponse> =
                        Gson().fromJson(result.errorBody()?.charStream(),type)
                    error.status= result.code()
                    emit(BaseResult.Error(error))
             }
         }
    }
}



