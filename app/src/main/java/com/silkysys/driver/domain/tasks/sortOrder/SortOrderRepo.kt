package com.silkysys.driver.domain.tasks.sortOrder

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.sortOrder.dto.SortOrderResponse
import com.silkysys.driver.domain.tasks.sortOrder.entity.SortOrderEntity
import kotlinx.coroutines.flow.Flow


interface SortOrderRepo {

    suspend fun getSortedOrder(
        taskId:Int,
        lat: Double,
        lng: Double
    ): Flow<BaseResult<SortOrderEntity, WrappedResponse<SortOrderResponse>>>
}