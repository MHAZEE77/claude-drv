package com.silkysys.driver.data.authentication.sendEmail

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.authentication.sendEmail.dto.SendEmailRequest
import com.silkysys.driver.data.authentication.sendEmail.dto.SendEmailResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.sendEmail.SendEmailRepo
import com.silkysys.driver.domain.authentication.sendEmail.entity.SendEmailEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class SendEmailRepoImpl @Inject constructor(private val apiService: ApiService) :SendEmailRepo {
    override suspend fun sendEmail(sendEmailRequest: SendEmailRequest):
            Flow<BaseResult<SendEmailEntity, WrappedResponse<SendEmailResponse>>> {
        return flow {

            val response = apiService.sendEmail(sendEmailRequest)
            if (response.isSuccessful){
             val sendEmailEntity = SendEmailEntity(response.message())
             emit(BaseResult.Success(sendEmailEntity))
            }else{
                val type =object :TypeToken<WrappedResponse<SendEmailResponse>>(){}.type
                val error: WrappedResponse<SendEmailResponse> =
                    Gson().fromJson(response.errorBody()!!.charStream(),type)
                    error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}