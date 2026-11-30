package com.silkysys.driver.domain.authentication.createNewPassword

import com.silkysys.driver.data.authentication.createNewPassword.dto.CreateNewPasswordRequest
import com.silkysys.driver.data.authentication.createNewPassword.dto.CreateNewPasswordResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.createNewPassword.entity.CreateNewPasswordEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface CreateNewPasswordRepo {
    suspend fun createNewPassword(createNewPasswordRequest: CreateNewPasswordRequest):
            Flow<BaseResult<CreateNewPasswordEntity,WrappedResponse<CreateNewPasswordResponse>>>
}