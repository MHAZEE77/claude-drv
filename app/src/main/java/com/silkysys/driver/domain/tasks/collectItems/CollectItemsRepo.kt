package com.silkysys.driver.domain.tasks.collectItems

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.collectItems.dto.CollectItemsResponse
import com.silkysys.driver.data.tasks.collectItems.request.CollectItemsRequest
import com.silkysys.driver.domain.tasks.collectItems.entity.CollectItemsEntity
import kotlinx.coroutines.flow.Flow

interface CollectItemsRepo {

    suspend fun collectItems(request: CollectItemsRequest): Flow<BaseResult<CollectItemsEntity, WrappedResponse<CollectItemsResponse>>>
}