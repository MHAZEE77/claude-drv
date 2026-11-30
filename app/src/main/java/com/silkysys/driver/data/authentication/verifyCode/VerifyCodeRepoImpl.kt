package com.silkysys.driver.data.authentication.verifyCode

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.authentication.verifyCode.dto.VerifyCodeRequest
import com.silkysys.driver.data.authentication.verifyCode.dto.VerifyCodeResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.verifyCode.VerifyCodeRepo
import com.silkysys.driver.domain.authentication.verifyCode.entity.VerifyCodeEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class VerifyCodeRepoImpl @Inject constructor(private val apiService: ApiService) :VerifyCodeRepo{
    override suspend fun verifyCode(verifyCodeRequest: VerifyCodeRequest):
            Flow<BaseResult<VerifyCodeEntity, WrappedResponse<VerifyCodeResponse>>> {
        return flow {
            val response= apiService.verifyCode(verifyCodeRequest)
            if (response.isSuccessful){
                val verifyCodeEntity= VerifyCodeEntity(response.message())
                emit(BaseResult.Success(verifyCodeEntity))
            }else{
                val type= object :TypeToken<WrappedResponse<VerifyCodeResponse>>(){}.type
                val error: WrappedResponse<VerifyCodeResponse> =
                    Gson().fromJson(response.errorBody()!!.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }

}