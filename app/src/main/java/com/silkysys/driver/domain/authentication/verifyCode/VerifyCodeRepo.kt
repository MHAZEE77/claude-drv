package com.silkysys.driver.domain.authentication.verifyCode

import com.silkysys.driver.data.authentication.verifyCode.dto.VerifyCodeRequest
import com.silkysys.driver.data.authentication.verifyCode.dto.VerifyCodeResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.verifyCode.entity.VerifyCodeEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface VerifyCodeRepo {
    suspend fun verifyCode(verifyCodeRequest: VerifyCodeRequest):
            Flow<BaseResult<VerifyCodeEntity,WrappedResponse<VerifyCodeResponse>>>
}