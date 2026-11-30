package com.silkysys.driver.data.tasks.completeTask

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.completeTask.dto.CompleteTaskResponse
import com.silkysys.driver.domain.tasks.completeTask.CompleteTaskRepo
import com.silkysys.driver.domain.tasks.completeTask.entity.CompleteTaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MultipartBody
import org.json.JSONArray
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/30/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

class CompleteTaskRepoImpl @Inject constructor(private val apiService: ApiService) : CompleteTaskRepo{
    override suspend fun completeTask(
        taskId: Int, time: String,
        code: String,
        signature: MultipartBody.Part?,
        picture: MultipartBody.Part?,
        idPhoto: MultipartBody.Part?,
        latitude: String, longitude: String
    ): Flow<BaseResult<CompleteTaskEntity, WrappedResponse<CompleteTaskResponse>>> {
        return flow {
         val response= apiService.completeTask(
             taskId,time,code,signature,
             picture,idPhoto,latitude,longitude)
         if (response.isSuccessful){
             val completeTaskEntity= CompleteTaskEntity(
                 response.body()!!.data!!.tripId,
                 response.body()?.message!!)
             emit(BaseResult.Success(completeTaskEntity))
         }else{
             val type= object : TypeToken<WrappedResponse<CompleteTaskResponse>>(){}.type
             val error : WrappedResponse<CompleteTaskResponse> =
                 Gson().fromJson(response.errorBody()?.charStream(),type)
             error.status= response.code()
             emit(BaseResult.Error(error))
         }
        }
    }
}