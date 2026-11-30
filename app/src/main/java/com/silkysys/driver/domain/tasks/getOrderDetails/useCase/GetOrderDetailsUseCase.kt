package com.silkysys.driver.domain.tasks.getOrderDetails.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.getOrderDetails.dto.GetOrderDetailsResponse
import com.silkysys.driver.domain.tasks.getOrderDetails.GetOrderDetailsRepo
import com.silkysys.driver.domain.tasks.getOrderDetails.entity.GetOrderDetailsEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/14/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class GetOrderDetailsUseCase @Inject constructor(private val getOrderDetailsRepo: GetOrderDetailsRepo) {
    suspend fun getOrderDetails(taskId: Int,lat: Double,lng: Double):
            Flow<BaseResult<GetOrderDetailsEntity,WrappedResponse<GetOrderDetailsResponse>>>{
        return getOrderDetailsRepo.getOrderDetails(taskId,lat,lng)
    }
}