package com.silkysys.driver.data.tasks.collectItems

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.collectItems.dto.CollectItemsResponse
import com.silkysys.driver.data.tasks.collectItems.request.CollectItemsRequest
import com.silkysys.driver.domain.tasks.collectItems.CollectItemsRepo
import com.silkysys.driver.domain.tasks.collectItems.entity.CollectItemsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class CollectItemsRepoImpl @Inject constructor(private val apiService: ApiService) :
    CollectItemsRepo {
    override suspend fun collectItems(request: CollectItemsRequest):
            Flow<BaseResult<CollectItemsEntity, WrappedResponse<CollectItemsResponse>>> {
        return flow {
            val response = apiService.postItems(request)
            if (response.isSuccessful) {
                val collectItemsResponse = response.body()?.data

                val collectItemsEntity = CollectItemsEntity(
                    message = collectItemsResponse?.message, status = collectItemsResponse?.status
                )

                emit(BaseResult.Success(collectItemsEntity))

            } else {
                val type = object : TypeToken<WrappedResponse<CollectItemsResponse>>() {}.type
                val error: WrappedResponse<CollectItemsResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(), type)
                error.status = response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}