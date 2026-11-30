package com.silkysys.driver.data.vehicle.submitFuel

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.vehicle.submitFuel.dto.SubmitFuelResponse
import com.silkysys.driver.data.vehicle.submitOdometer.submitOdometer.dto.SubmitOdometerResponse
import com.silkysys.driver.domain.vehicle.submitFuel.SubmitFuelRepo
import com.silkysys.driver.domain.vehicle.submitFuel.entity.SubmitFuelEntity
import com.silkysys.driver.domain.vehicle.submitOdometer.SubmitOdometerRepo
import com.silkysys.driver.domain.vehicle.submitOdometer.entity.SubmitOdometerEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MultipartBody
import retrofit2.http.Query
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 4/1/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class SubmitFuelRepoImpl @Inject constructor(private val apiService: ApiService):
    SubmitFuelRepo {
    override suspend fun submitFuelWithPic(date: String,value: Double,mileage: Double,unit: Double,price: Double
        ,image: MultipartBody.Part): Flow<BaseResult<SubmitFuelEntity, WrappedResponse<SubmitFuelResponse>>> {
        return flow {
            val response= apiService.submitFuelWithPicture(date,value,mileage,unit,price,image)
            if (response.isSuccessful){
                val message= response.body()?.message
                emit(BaseResult.Success(SubmitFuelEntity(message!!)))
            }else{
                val type= object : TypeToken<WrappedResponse<SubmitFuelResponse>> (){}.type
                val error: WrappedResponse<SubmitFuelResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }

    override suspend fun submitFuel(
        date: String,
        value: Double,
        mileage: Double,
        unit: Double,
        price: Double
    ): Flow<BaseResult<SubmitFuelEntity, WrappedResponse<SubmitFuelResponse>>> {
        return flow {
            val response= apiService.submitFuel(date,value,mileage,unit,price)
            if (response.isSuccessful){
                val message= response.body()?.message
                emit(BaseResult.Success(SubmitFuelEntity(message!!)))
            }else{
                val type= object : TypeToken<WrappedResponse<SubmitFuelResponse>> (){}.type
                val error: WrappedResponse<SubmitFuelResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}