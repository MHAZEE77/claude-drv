package com.silkysys.driver.domain.tasks.collectItems.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.collectItems.dto.CollectItemsResponse
import com.silkysys.driver.data.tasks.collectItems.request.CollectItemsRequest
import com.silkysys.driver.domain.tasks.collectItems.CollectItemsRepo
import com.silkysys.driver.domain.tasks.collectItems.entity.CollectItemsEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CollectItemsUseCase @Inject constructor(private val collectItemsRepo: CollectItemsRepo) {
    suspend fun collectItems(request: CollectItemsRequest): Flow<BaseResult<CollectItemsEntity, WrappedResponse<CollectItemsResponse>>> {
        return collectItemsRepo.collectItems(request)

    }
}