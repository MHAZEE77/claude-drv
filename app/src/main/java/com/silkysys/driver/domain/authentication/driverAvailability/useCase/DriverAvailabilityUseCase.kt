package com.silkysys.driver.domain.authentication.driverAvailability.useCase

import com.silkysys.driver.data.authentication.driverAvailability.dto.DriverAvailabilityResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.driverAvailability.DriverAvailabilityRepo
import com.silkysys.driver.domain.authentication.driverAvailability.entity.DriverAvailabilityEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 6/12/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class DriverAvailabilityUseCase @Inject constructor(private val driverAvailabilityRepo: DriverAvailabilityRepo){
    suspend fun setDriverAvailability(lat: Double,lang: Double):
            Flow<BaseResult<DriverAvailabilityEntity, WrappedResponse<DriverAvailabilityResponse>>> {
        return driverAvailabilityRepo.setDriverAvailability(lat,lang)
    }
}