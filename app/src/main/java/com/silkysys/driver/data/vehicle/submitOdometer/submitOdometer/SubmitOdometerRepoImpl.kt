package com.silkysys.driver.data.vehicle.submitOdometer.submitOdometer

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.vehicle.submitOdometer.submitOdometer.dto.SubmitOdometerResponse
import com.silkysys.driver.domain.vehicle.submitOdometer.SubmitOdometerRepo
import com.silkysys.driver.domain.vehicle.submitOdometer.entity.SubmitOdometerEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MultipartBody
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 7/4/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class SubmitOdometerRepoImpl @Inject constructor(private val apiService: ApiService): SubmitOdometerRepo {
    override suspend fun submitOdometerWithPic(value: Double,image: MultipartBody.Part): Flow<BaseResult<SubmitOdometerEntity, WrappedResponse<SubmitOdometerResponse>>> {
        return flow {
            val response= apiService.submitOdometerWithPicture(value,image)
            if (response.isSuccessful){
                val message= response.body()?.message
                emit(BaseResult.Success(SubmitOdometerEntity(message!!)))
            }else{
                val type= object : TypeToken<WrappedResponse<SubmitOdometerResponse>> (){}.type
                val error: WrappedResponse<SubmitOdometerResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                    error.status= response.code()
                    emit(BaseResult.Error(error))
            }
        }
    }

    override suspend fun submitOdometer(value: Double): Flow<BaseResult<SubmitOdometerEntity, WrappedResponse<SubmitOdometerResponse>>> {
        return flow {
            val response= apiService.submitOdometer(value)
            if (response.isSuccessful){
                val message= response.body()?.message
                emit(BaseResult.Success(SubmitOdometerEntity(message!!)))
            }else{
                val type= object : TypeToken<WrappedResponse<SubmitOdometerResponse>> (){}.type
                val error: WrappedResponse<SubmitOdometerResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
             }
        }
    }
}