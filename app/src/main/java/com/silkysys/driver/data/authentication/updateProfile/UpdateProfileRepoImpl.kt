package com.silkysys.driver.data.authentication.updateProfile

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.authentication.updateProfile.dto.UpdateProfileRequest
import com.silkysys.driver.data.authentication.updateProfile.dto.UpdateProfileResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.updateProfile.UpdateProfileRepo
import com.silkysys.driver.domain.authentication.updateProfile.entity.UpdateProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MultipartBody
import retrofit2.http.Query
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 6/11/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

class UpdateProfileRepoImpl @Inject constructor(private val apiService: ApiService): UpdateProfileRepo {
    override suspend fun updateProfile(updateProfileRequest: UpdateProfileRequest)
    : Flow<BaseResult<UpdateProfileEntity, WrappedResponse<UpdateProfileResponse>>> {
        return flow {
            val response = apiService.updateProfile(updateProfileRequest)
            if (response.isSuccessful) {
                val updateProfileEntity= UpdateProfileEntity(response.body()!!.message)
                emit(BaseResult.Success(updateProfileEntity))
            } else {
                val type = object : TypeToken<WrappedResponse<UpdateProfileResponse>>(){}.type
                val error: WrappedResponse<UpdateProfileResponse> =
                    Gson().fromJson(response.errorBody()!!.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}