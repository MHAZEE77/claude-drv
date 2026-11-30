package com.silkysys.driver.domain.authentication.createNewPassword.useCase

import com.silkysys.driver.data.authentication.createNewPassword.dto.CreateNewPasswordRequest
import com.silkysys.driver.data.authentication.createNewPassword.dto.CreateNewPasswordResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.createNewPassword.CreateNewPasswordRepo
import com.silkysys.driver.domain.authentication.createNewPassword.entity.CreateNewPasswordEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class CreateNewPasswordUseCase @Inject constructor(private val createNewPasswordRepo: CreateNewPasswordRepo) {
    suspend fun createNewPassword(createNewPasswordRequest: CreateNewPasswordRequest):
            Flow<BaseResult<CreateNewPasswordEntity,WrappedResponse<CreateNewPasswordResponse>>>{
        return createNewPasswordRepo.createNewPassword(createNewPasswordRequest)
    }
}