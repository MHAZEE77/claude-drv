package com.silkysys.driver.domain.vehicle.submitOdometer

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.vehicle.submitOdometer.submitOdometer.dto.SubmitOdometerResponse
import com.silkysys.driver.domain.vehicle.submitOdometer.entity.SubmitOdometerEntity
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody

/**
 *
 * Created by: Mahmoud Ibrahim on 7/4/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface SubmitOdometerRepo {
    suspend fun submitOdometerWithPic(value: Double,image: MultipartBody.Part):
            Flow<BaseResult<SubmitOdometerEntity,WrappedResponse<SubmitOdometerResponse>>>
    suspend fun submitOdometer(value: Double):
            Flow<BaseResult<SubmitOdometerEntity,WrappedResponse<SubmitOdometerResponse>>>

}