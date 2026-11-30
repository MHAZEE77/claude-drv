package com.silkysys.driver.domain.tasks.exceptions.useCase

import com.silkysys.driver.domain.tasks.exceptions.ExceptionReasonsRepo
import javax.inject.Inject

class GetExceptionReasonsUseCase @Inject constructor(private val exceptionReasonsRepo: ExceptionReasonsRepo) {
    suspend operator fun invoke(status:String)  = exceptionReasonsRepo.getExceptionReasons(status)
}