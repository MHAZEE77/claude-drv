package com.silkysys.driver.data.tasks.exceptions

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.exceptions.dto.ExceptionReasonsResponse
import com.silkysys.driver.data.tasks.exceptions.dto.PostExceptionReasonsResponse
import com.silkysys.driver.data.tasks.exceptions.request.ExceptionReasonsRequest
import com.silkysys.driver.domain.tasks.exceptions.ExceptionReasonsRepo
import com.silkysys.driver.domain.tasks.exceptions.entity.ExceptionReasonsEntity
import com.silkysys.driver.domain.tasks.exceptions.entity.PostExceptionReasonsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class ExceptionReasonsRepoImpl @Inject constructor(val apiService: ApiService) :
    ExceptionReasonsRepo {
    override suspend fun getExceptionReasons(status: String): Flow<BaseResult<ExceptionReasonsEntity, WrappedListResponse<ExceptionReasonsResponse>>> {
        return flow {
            val response = apiService.getExceptionsDetails(status)
            if (response.isSuccessful) {
                val exceptionReasons = response.body()?.data
                val exceptionsEntityList = mutableListOf<ExceptionReasonsEntity.ExceptionsReasons>()

                exceptionReasons?.forEach {
                    exceptionsEntityList.add(
                        ExceptionReasonsEntity.ExceptionsReasons(
                            id = it.id,
                            reason = it.reason
                        )
                    )
                }
                val entity = ExceptionReasonsEntity(exceptionsEntityList)
                emit(BaseResult.Success(entity))
            } else {
                val type =
                    object : TypeToken<WrappedListResponse<ExceptionReasonsResponse>>() {}.type
                val error: WrappedListResponse<ExceptionReasonsResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(), type)
                error.status = response.code()
                emit(BaseResult.Error(error))
            }
        }
    }

    override suspend fun postExceptionReason(request: ExceptionReasonsRequest): Flow<BaseResult<PostExceptionReasonsEntity, WrappedResponse<PostExceptionReasonsResponse>>> {
        return flow {
            val response = apiService.postExceptionReason(request)
            if (response.isSuccessful) {
                val reasonResponse = response.body()?.data
                val reasonEntity = PostExceptionReasonsEntity(
                    id = reasonResponse?.id,
                    deliveryAddress = reasonResponse?.deliveryAddress,
                    notes = reasonResponse?.notes,
                    message = response.message(),
                    shipment = reasonResponse?.shipment
                )
                emit(BaseResult.Success(reasonEntity))
            } else {
                val type =
                    object : TypeToken<WrappedResponse<PostExceptionReasonsResponse>>() {}.type
                val error: WrappedResponse<PostExceptionReasonsResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(), type)
                error.status = response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}













