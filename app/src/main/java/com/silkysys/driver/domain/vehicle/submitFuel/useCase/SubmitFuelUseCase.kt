package com.silkysys.driver.domain.vehicle.submitFuel.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.vehicle.submitFuel.dto.SubmitFuelResponse
import com.silkysys.driver.data.vehicle.submitOdometer.submitOdometer.dto.SubmitOdometerResponse
import com.silkysys.driver.domain.vehicle.submitFuel.SubmitFuelRepo
import com.silkysys.driver.domain.vehicle.submitFuel.entity.SubmitFuelEntity
import com.silkysys.driver.domain.vehicle.submitOdometer.entity.SubmitOdometerEntity
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 4/1/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class SubmitFuelUseCase @Inject constructor(private val submitFuelRepo: SubmitFuelRepo) {
    suspend fun submitFuelWithPic(date: String,value: Double,mileage: Double,unit: Double,
                                    price: Double,image: MultipartBody.Part):
            Flow<BaseResult<SubmitFuelEntity, WrappedResponse<SubmitFuelResponse>>> {
        return submitFuelRepo.submitFuelWithPic(date,value,mileage,unit,price,image)
    }
    suspend fun submitFuel(date: String,value: Double,mileage: Double,unit: Double,
                           price: Double):
            Flow<BaseResult<SubmitFuelEntity, WrappedResponse<SubmitFuelResponse>>> {
        return submitFuelRepo.submitFuel(date,value,mileage,unit,price)
    }
}