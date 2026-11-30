package com.silkysys.driver.data.tasks.cancelReasons

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.cancelReasons.dto.CancelReasonsResponse
import com.silkysys.driver.domain.tasks.cancelReasons.CancelReasonsRepo
import com.silkysys.driver.domain.tasks.cancelReasons.entity.CancelReasonsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class CancelReasonsRepoImpl @Inject constructor(private val apiService: ApiService): CancelReasonsRepo {
    override suspend fun cancelReasons(): Flow<BaseResult<CancelReasonsEntity, WrappedListResponse<CancelReasonsResponse>>> {
        return flow {
            val response= apiService.cancelReasons()
            if (response.isSuccessful){
                val reasons= ArrayList<CancelReasonsEntity.Reasons>()
                response.body()?.data?.forEach {
                    reasons.add(CancelReasonsEntity.Reasons(it.id,it.code,it.description,it.type))
                }
                val cancelReasonsEntity= CancelReasonsEntity(reasons)
                emit(BaseResult.Success(cancelReasonsEntity))
            }else{
                val type= object :TypeToken<WrappedListResponse<CancelReasonsResponse>>(){}.type
                val error: WrappedListResponse<CancelReasonsResponse> =
                Gson().fromJson(response.errorBody()?.charStream(),type)
                    error.status= response.code()
                    emit(BaseResult.Error(error))
            }
        }
    }
}