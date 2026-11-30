package com.silkysys.driver.domain.authentication.changePassword

import com.silkysys.driver.data.authentication.changePassword.dto.ChangePasswordRequest
import com.silkysys.driver.data.authentication.changePassword.dto.ChangePasswordResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.changePassword.entity.ChangePasswordEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 5/31/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface ChangePasswordRepo {
    suspend fun changePassword(changePasswordRequest: ChangePasswordRequest):
            Flow<BaseResult<ChangePasswordEntity,WrappedResponse<ChangePasswordResponse>>>
}