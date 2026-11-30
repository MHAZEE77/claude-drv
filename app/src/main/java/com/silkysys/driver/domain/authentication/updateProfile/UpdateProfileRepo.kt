package com.silkysys.driver.domain.authentication.updateProfile

import com.silkysys.driver.data.authentication.updateProfile.dto.UpdateProfileRequest
import com.silkysys.driver.data.authentication.updateProfile.dto.UpdateProfileResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.updateProfile.entity.UpdateProfileEntity
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody

/**
 *
 * Created by: Mahmoud Ibrahim on 6/11/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface UpdateProfileRepo {
    suspend fun updateProfile(updateProfileRequest: UpdateProfileRequest)
            : Flow<BaseResult<UpdateProfileEntity, WrappedResponse<UpdateProfileResponse>>>
}