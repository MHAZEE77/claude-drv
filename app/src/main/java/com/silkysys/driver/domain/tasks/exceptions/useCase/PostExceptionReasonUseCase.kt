package com.silkysys.driver.domain.tasks.exceptions.useCase

import com.silkysys.driver.data.tasks.exceptions.request.ExceptionReasonsRequest
import com.silkysys.driver.domain.tasks.exceptions.ExceptionReasonsRepo
import javax.inject.Inject

class PostExceptionReasonUseCase @Inject constructor(private val exceptionReasonsRepo: ExceptionReasonsRepo) {
    suspend operator fun invoke(request: ExceptionReasonsRequest) =
        exceptionReasonsRepo.postExceptionReason(request)
}