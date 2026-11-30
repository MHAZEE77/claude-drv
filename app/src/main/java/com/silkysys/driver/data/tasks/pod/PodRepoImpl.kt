package com.silkysys.driver.data.tasks.pod

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.pod.dto.PodResponse
import com.silkysys.driver.domain.tasks.pod.PodRepo
import com.silkysys.driver.domain.tasks.pod.entity.PodEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/21/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class PodRepoImpl @Inject constructor(private val apiService: ApiService) : PodRepo {
    override suspend fun getPodSetting(taskId: Int): Flow<BaseResult<PodEntity, WrappedListResponse<PodResponse>>> {
        return flow {
            val response= apiService.getPodSetting(taskId)
            val listOfPOD= ArrayList<PodEntity.POD>()
            if (response.isSuccessful){
                response.body()?.data?.forEach {
                    listOfPOD.add(PodEntity.POD(it.id,it.type,it.required,it.value,it.option,it.optionString,it.imageUrl,it.transType))
                }
                emit(BaseResult.Success(PodEntity(listOfPOD)))
            }else{
                val type= object : TypeToken<WrappedListResponse<PodResponse>>(){}.type
                val error: WrappedListResponse<PodResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}