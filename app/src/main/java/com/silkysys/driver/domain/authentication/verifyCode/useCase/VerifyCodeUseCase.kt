package com.silkysys.driver.domain.authentication.verifyCode.useCase

import com.silkysys.driver.data.authentication.verifyCode.dto.VerifyCodeRequest
import com.silkysys.driver.data.authentication.verifyCode.dto.VerifyCodeResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.verifyCode.VerifyCodeRepo
import com.silkysys.driver.domain.authentication.verifyCode.entity.VerifyCodeEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class VerifyCodeUseCase @Inject constructor(private val verifyCodeRepo: VerifyCodeRepo){
    suspend fun verifyCode(verifyCodeRequest: VerifyCodeRequest):
            Flow<BaseResult<VerifyCodeEntity,WrappedResponse<VerifyCodeResponse>>>{
        return verifyCodeRepo.verifyCode(verifyCodeRequest)
    }

}