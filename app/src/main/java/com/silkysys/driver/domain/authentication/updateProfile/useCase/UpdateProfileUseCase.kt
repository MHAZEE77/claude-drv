package com.silkysys.driver.domain.authentication.updateProfile.useCase

import com.silkysys.driver.data.authentication.updateProfile.dto.UpdateProfileRequest
import com.silkysys.driver.data.authentication.updateProfile.dto.UpdateProfileResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.updateProfile.UpdateProfileRepo
import com.silkysys.driver.domain.authentication.updateProfile.entity.UpdateProfileEntity
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 6/11/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class UpdateProfileUseCase @Inject constructor(private val updateProfileRepo: UpdateProfileRepo) {
    suspend fun updateProfile(updateProfileRequest: UpdateProfileRequest)
    :Flow<BaseResult<UpdateProfileEntity,WrappedResponse<UpdateProfileResponse>>> {
        return updateProfileRepo.updateProfile(updateProfileRequest)
    }
}