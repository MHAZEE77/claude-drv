package com.silkysys.driver.domain.authentication.updatePicture

import com.silkysys.driver.data.authentication.updatePicture.dto.UpdatePictureResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.updatePicture.entity.UpdatePictureEntity
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody

/**
 *
 * Created by: Mahmoud Ibrahim on 6/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface UpdatePictureRepo {
    suspend fun updatePicture(image: MultipartBody.Part):
            Flow<BaseResult<UpdatePictureEntity,WrappedResponse<UpdatePictureResponse>>>
}