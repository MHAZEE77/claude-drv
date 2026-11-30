package com.silkysys.driver.domain.vehicle.showVehicle

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.vehicle.showVehicle.dto.ShowVehicleResponse
import com.silkysys.driver.domain.vehicle.showVehicle.entity.ShowVehicleEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 3/31/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface ShowVehicleRepo {
    suspend fun getVehicleDetails(): Flow<BaseResult<ShowVehicleEntity,WrappedResponse<ShowVehicleResponse>>>
}