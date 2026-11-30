package com.silkysys.driver.data.tasks.completeOption

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.completeOption.dto.CompleteOptionsResponse
import com.silkysys.driver.domain.tasks.completeOptions.CompleteOptionsRepo
import com.silkysys.driver.domain.tasks.completeOptions.entity.CompleteOptionsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/29/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class CompleteOptionsRepoImpl @Inject constructor(private val apiService: ApiService): CompleteOptionsRepo{
    override suspend fun getCompleteOptions(statusId: Int): Flow<BaseResult<CompleteOptionsEntity, WrappedListResponse<CompleteOptionsResponse>>> {
        return flow {
            val response= apiService.getCompleteOptions(statusId)
            if (response.isSuccessful){
                val options= ArrayList<CompleteOptionsEntity.CompleteOption>()
                response.body()?.data?.forEach{ it ->
                    val id: Int = it.id
                    val name: String = it.name
                    val fields= ArrayList<CompleteOptionsEntity.CompleteOption.Fields>()
                    it.fields.forEach { field->
                     fields.add(CompleteOptionsEntity.CompleteOption.Fields(field.name,field.type))}
                options.add(CompleteOptionsEntity.CompleteOption(id,name,fields))
                }
                emit(BaseResult.Success(CompleteOptionsEntity(options)))
            }else{
                val type= object : TypeToken<WrappedListResponse<CompleteOptionsResponse>>(){}.type
                val error: WrappedListResponse<CompleteOptionsResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}