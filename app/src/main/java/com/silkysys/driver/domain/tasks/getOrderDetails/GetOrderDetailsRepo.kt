package com.silkysys.driver.domain.tasks.getOrderDetails

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.getOrderDetails.dto.GetOrderDetailsResponse
import com.silkysys.driver.domain.tasks.getOrderDetails.entity.GetOrderDetailsEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 5/14/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface GetOrderDetailsRepo {
    suspend fun getOrderDetails(taskId: Int,lat: Double,lng: Double): Flow<BaseResult<GetOrderDetailsEntity,WrappedResponse<GetOrderDetailsResponse>>>
}