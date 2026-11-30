package com.silkysys.driver.domain.authentication.sendEmail

import com.silkysys.driver.data.authentication.sendEmail.dto.SendEmailRequest
import com.silkysys.driver.data.authentication.sendEmail.dto.SendEmailResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.sendEmail.entity.SendEmailEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

interface SendEmailRepo {
    suspend fun sendEmail(sendEmailRequest: SendEmailRequest):
            Flow<BaseResult<SendEmailEntity,WrappedResponse<SendEmailResponse>>>
}