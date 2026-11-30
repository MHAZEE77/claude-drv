package com.silkysys.driver.data.authentication.signIn

import android.annotation.SuppressLint
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.authentication.signIn.dto.SignInRequest
import com.silkysys.driver.data.authentication.signIn.dto.SignInResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.signIn.SignInRepo
import com.silkysys.driver.domain.authentication.signIn.entity.LogoutEntity
import com.silkysys.driver.domain.authentication.signIn.entity.LogoutResponse
import com.silkysys.driver.domain.authentication.signIn.entity.SignInEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class SignInRepoImpl @Inject constructor(private val apiService: ApiService)
    : SignInRepo {

    @SuppressLint("SuspiciousIndentation")
    override fun signIn(signInRequest: SignInRequest):
            Flow<BaseResult<SignInEntity, WrappedResponse<SignInResponse>>> {
        return flow {
            val response = apiService.signIn(signInRequest)
            if (response.isSuccessful) {
                val body = response.body()?.data!!
                val signInEntity = SignInEntity(body.token, body.tenant)
                emit(BaseResult.Success(signInEntity))
            } else {
                val type = object : TypeToken<WrappedResponse<SignInResponse>>() {}.type
                val error: WrappedResponse<SignInResponse> =
                    Gson().fromJson(response.errorBody()!!.charStream(), type)
                error.status = response.code()
                emit(BaseResult.Error(error))
            }
        }
    }

    override fun logout():
            Flow<BaseResult<LogoutEntity, WrappedResponse<LogoutResponse>>> {
        return flow {
            val response = apiService.logout()
            if (response.isSuccessful) {
                val message = response.body()?.data?.message.orEmpty()
                emit(BaseResult.Success(LogoutEntity(message)))
            } else {
                val type = object : TypeToken<WrappedResponse<LogoutResponse>>() {}.type
                val error: WrappedResponse<LogoutResponse> =
                    Gson().fromJson(response.errorBody()!!.charStream(), type)
                error.status = response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}