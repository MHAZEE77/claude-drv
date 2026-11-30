package com.silkysys.driver.domain.authentication.driverAvailability

import com.silkysys.driver.data.authentication.driverAvailability.dto.DriverAvailabilityResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.driverAvailability.entity.DriverAvailabilityEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 6/12/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface DriverAvailabilityRepo {
    suspend fun setDriverAvailability(lat: Double,lang: Double): Flow<BaseResult<DriverAvailabilityEntity,WrappedResponse<DriverAvailabilityResponse>>>
}