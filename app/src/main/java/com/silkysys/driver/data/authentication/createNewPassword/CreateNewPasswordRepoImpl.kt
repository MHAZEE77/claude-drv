package com.silkysys.driver.data.authentication.createNewPassword

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.authentication.createNewPassword.dto.CreateNewPasswordRequest
import com.silkysys.driver.data.authentication.createNewPassword.dto.CreateNewPasswordResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.createNewPassword.CreateNewPasswordRepo
import com.silkysys.driver.domain.authentication.createNewPassword.entity.CreateNewPasswordEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class CreateNewPasswordRepoImpl @Inject constructor(private val apiService: ApiService):
    CreateNewPasswordRepo {
    override suspend fun createNewPassword(createNewPasswordRequest: CreateNewPasswordRequest): Flow<BaseResult<CreateNewPasswordEntity, WrappedResponse<CreateNewPasswordResponse>>> {
        return flow {
            val response= apiService.createNewPassword(createNewPasswordRequest)
            if (response.isSuccessful){
                val createNewPasswordEntity= CreateNewPasswordEntity(
                    response.body()!!.message)
                emit(BaseResult.Success(createNewPasswordEntity))
            }else{
                val type= object : TypeToken<WrappedResponse<CreateNewPasswordResponse>>(){}.type
                val error: WrappedResponse<CreateNewPasswordResponse> =
                    Gson().fromJson(response.errorBody()!!.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }

}