package com.silkysys.driver.domain.tasks.completeTask.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.completeTask.dto.CompleteTaskResponse
import com.silkysys.driver.domain.tasks.completeTask.CompleteTaskRepo
import com.silkysys.driver.domain.tasks.completeTask.entity.CompleteTaskEntity
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody
import org.json.JSONArray
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/30/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class CompleteTaskUseCase @Inject constructor(private val completeTaskRepo: CompleteTaskRepo){
    suspend fun completeTask(
        taskId: Int, time: String, code: String,
        signature: MultipartBody.Part?,
        picture: MultipartBody.Part?,
        idPhoto: MultipartBody.Part?,
        latitude: String, longitude: String):
            Flow<BaseResult<CompleteTaskEntity, WrappedResponse<CompleteTaskResponse>>>{
        return completeTaskRepo.completeTask(
            taskId,time,code,signature,picture,idPhoto,
            latitude,longitude)
    }
}