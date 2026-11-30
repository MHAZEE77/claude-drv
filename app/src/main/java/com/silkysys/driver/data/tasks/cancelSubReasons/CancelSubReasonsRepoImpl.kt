package com.silkysys.driver.data.tasks.cancelSubReasons

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.cancelReasons.dto.CancelReasonsResponse
import com.silkysys.driver.data.tasks.cancelSubReasons.dto.CancelSubReasonsResponse
import com.silkysys.driver.domain.tasks.cancelReasons.CancelReasonsRepo
import com.silkysys.driver.domain.tasks.cancelReasons.entity.CancelReasonsEntity
import com.silkysys.driver.domain.tasks.cancelSubReasons.CancelSubReasonsRepo
import com.silkysys.driver.domain.tasks.cancelSubReasons.entity.CancelSubReasonsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class CancelSubReasonsRepoImpl @Inject constructor(private val apiService: ApiService) :CancelSubReasonsRepo{
    override suspend fun cancelSubReasons(reasonId: Int): Flow<BaseResult<CancelSubReasonsEntity, WrappedListResponse<CancelSubReasonsResponse>>> {
        return flow {
            val response= apiService.cancelSubReasons(reasonId)
            if (response.isSuccessful){
                val reasons= ArrayList<CancelSubReasonsEntity.Reasons>()
                response.body()?.data?.forEach {
                    reasons.add(CancelSubReasonsEntity.Reasons(it.id,it.name,it.parentId))
                }
                val cancelReasonsEntity= CancelSubReasonsEntity(reasons)
                emit(BaseResult.Success(cancelReasonsEntity))
            }else{
                val type= object : TypeToken<WrappedListResponse<CancelSubReasonsResponse>>(){}.type
                val error: WrappedListResponse<CancelSubReasonsResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }

}