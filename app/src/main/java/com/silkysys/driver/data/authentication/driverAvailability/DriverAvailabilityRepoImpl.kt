package com.silkysys.driver.data.authentication.driverAvailability

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.authentication.driverAvailability.dto.DriverAvailabilityResponse
import com.silkysys.driver.data.authentication.profile.dto.UserResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.driverAvailability.DriverAvailabilityRepo
import com.silkysys.driver.domain.authentication.driverAvailability.entity.DriverAvailabilityEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 6/12/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class DriverAvailabilityRepoImpl @Inject constructor(private val apiService: ApiService) : DriverAvailabilityRepo{
    override suspend fun setDriverAvailability(lat: Double, lang: Double
    ): Flow<BaseResult<DriverAvailabilityEntity, WrappedResponse<DriverAvailabilityResponse>>> {
        return flow {
            val response = apiService.setDriverAvailability(lat, lang)
            if (response.isSuccessful) {
                val isAvailable = response.body()?.data?.isAvailable
                val driverAvailabilityEntity= DriverAvailabilityEntity(isAvailable!!)
                emit(BaseResult.Success(driverAvailabilityEntity))
            } else {
                val type= object : TypeToken<WrappedResponse<DriverAvailabilityResponse>>(){}.type
                val error: WrappedResponse<DriverAvailabilityResponse> =
                    Gson().fromJson(response.errorBody()!!.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}