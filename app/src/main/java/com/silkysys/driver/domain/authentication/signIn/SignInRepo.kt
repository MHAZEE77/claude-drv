package com.silkysys.driver.domain.authentication.signIn

import com.silkysys.driver.data.authentication.signIn.dto.SignInRequest
import com.silkysys.driver.data.authentication.signIn.dto.SignInResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.signIn.entity.LogoutEntity
import com.silkysys.driver.domain.authentication.signIn.entity.LogoutResponse
import com.silkysys.driver.domain.authentication.signIn.entity.SignInEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 5/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface SignInRepo {
    fun signIn(signInRequest: SignInRequest):
            Flow<BaseResult<SignInEntity,WrappedResponse<SignInResponse>>>

    fun logout():
            Flow<BaseResult<LogoutEntity, WrappedResponse<LogoutResponse>>>
}