package com.silkysys.driver.domain.authentication.changePassword.useCase

import com.silkysys.driver.data.authentication.changePassword.dto.ChangePasswordRequest
import com.silkysys.driver.data.authentication.changePassword.dto.ChangePasswordResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.changePassword.ChangePasswordRepo
import com.silkysys.driver.domain.authentication.changePassword.entity.ChangePasswordEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/31/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ChangePasswordUseCase @Inject constructor(private val changePasswordRepo: ChangePasswordRepo){
    suspend fun changePassword(changePasswordRequest: ChangePasswordRequest):
            Flow<BaseResult<ChangePasswordEntity, WrappedResponse<ChangePasswordResponse>>> {
        return  changePasswordRepo.changePassword(changePasswordRequest)
    }
}