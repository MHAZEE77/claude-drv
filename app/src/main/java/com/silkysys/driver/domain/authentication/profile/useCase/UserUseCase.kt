package com.silkysys.driver.domain.authentication.profile.useCase

import com.silkysys.driver.data.authentication.profile.dto.UserResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.profile.UserRepo
import com.silkysys.driver.domain.authentication.profile.entity.UserEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/30/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class UserUseCase @Inject  constructor(private val userRepo: UserRepo){
    suspend fun getUser() : Flow<BaseResult<UserEntity,WrappedResponse<UserResponse>>> {
        return userRepo.getUser()
    }
}