package com.silkysys.driver.data.authentication.updatePicture

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.authentication.updatePicture.dto.UpdatePictureResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.updatePicture.UpdatePictureRepo
import com.silkysys.driver.domain.authentication.updatePicture.entity.UpdatePictureEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MultipartBody
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 6/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class UpdatePictureRepoImpl @Inject constructor(private val apiService: ApiService): UpdatePictureRepo {
    override suspend fun updatePicture(image: MultipartBody.Part): Flow<BaseResult<UpdatePictureEntity, WrappedResponse<UpdatePictureResponse>>> {
        return flow {
            val response= apiService.updateProfilePicture(image)
        if (response.isSuccessful){
            val updatePictureEntity= UpdatePictureEntity(response.body()!!.data!!.image)
            emit(BaseResult.Success(updatePictureEntity))
        }else{
            val type= object : TypeToken<WrappedResponse<UpdatePictureResponse>>(){}.type
            val error: WrappedResponse<UpdatePictureResponse> = Gson().fromJson(response.errorBody()?.charStream(),type)
            error.status= response.code()
            emit(BaseResult.Error(error))
        }
    }
    }
}