package com.silkysys.driver.domain.authentication.sendEmail.useCase

import com.silkysys.driver.data.authentication.sendEmail.dto.SendEmailRequest
import com.silkysys.driver.data.authentication.sendEmail.dto.SendEmailResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.sendEmail.SendEmailRepo
import com.silkysys.driver.domain.authentication.sendEmail.entity.SendEmailEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

class SendEmailUseCase @Inject constructor(private val sendEmailRepo: SendEmailRepo) {
    suspend fun sendEmail(sendEmailRequest: SendEmailRequest):
            Flow<BaseResult<SendEmailEntity,WrappedResponse<SendEmailResponse>>>{

        return sendEmailRepo.sendEmail(sendEmailRequest)

    }
}