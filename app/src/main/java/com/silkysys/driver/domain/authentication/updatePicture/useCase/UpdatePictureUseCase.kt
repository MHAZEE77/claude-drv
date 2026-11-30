package com.silkysys.driver.domain.authentication.updatePicture.useCase

import com.silkysys.driver.data.authentication.updatePicture.dto.UpdatePictureResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.updatePicture.UpdatePictureRepo
import com.silkysys.driver.domain.authentication.updatePicture.entity.UpdatePictureEntity
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 6/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class UpdatePictureUseCase @Inject constructor(private val updatePictureRepo: UpdatePictureRepo){
    suspend fun updatePicture(image: MultipartBody.Part):
            Flow<BaseResult<UpdatePictureEntity,WrappedResponse<UpdatePictureResponse>>>{
        return updatePictureRepo.updatePicture(image)
    }
}