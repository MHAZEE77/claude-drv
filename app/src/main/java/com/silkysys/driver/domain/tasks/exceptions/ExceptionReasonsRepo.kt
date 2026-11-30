package com.silkysys.driver.domain.tasks.exceptions

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.exceptions.dto.ExceptionReasonsResponse
import com.silkysys.driver.data.tasks.exceptions.dto.PostExceptionReasonsResponse
import com.silkysys.driver.data.tasks.exceptions.request.ExceptionReasonsRequest
import com.silkysys.driver.domain.tasks.exceptions.entity.ExceptionReasonsEntity
import com.silkysys.driver.domain.tasks.exceptions.entity.PostExceptionReasonsEntity
import kotlinx.coroutines.flow.Flow

interface ExceptionReasonsRepo {

    suspend fun getExceptionReasons(status: String): Flow<BaseResult<ExceptionReasonsEntity, WrappedListResponse<ExceptionReasonsResponse>>>

    suspend fun postExceptionReason(request : ExceptionReasonsRequest) : Flow<BaseResult<PostExceptionReasonsEntity,WrappedResponse<PostExceptionReasonsResponse>>>
}