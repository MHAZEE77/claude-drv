package com.silkysys.driver.data.authentication.changePassword

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.authentication.changePassword.dto.ChangePasswordRequest
import com.silkysys.driver.data.authentication.changePassword.dto.ChangePasswordResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.changePassword.ChangePasswordRepo
import com.silkysys.driver.domain.authentication.changePassword.entity.ChangePasswordEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/31/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ChangePasswordRepoImpl  @Inject constructor(private val apiService: ApiService) : ChangePasswordRepo{
    override suspend fun changePassword(changePasswordRequest: ChangePasswordRequest):
            Flow<BaseResult<ChangePasswordEntity, WrappedResponse<ChangePasswordResponse>>> {
        return flow {
        val response= apiService.changePassword(changePasswordRequest)
        if(response.isSuccessful){
            val changePasswordEntity= ChangePasswordEntity(response.body()!!.message)
            emit(BaseResult.Success(changePasswordEntity))
        }else{
            val type= object :TypeToken<WrappedResponse<ChangePasswordResponse>>(){}.type
            val error: WrappedResponse<ChangePasswordResponse> =
                Gson().fromJson(response.errorBody()!!.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}