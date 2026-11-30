package com.silkysys.driver.data.reportIssue.reportTypes

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.reportIssue.reportTypes.dto.ReportTypesResponse
import com.silkysys.driver.domain.reportIssue.reportTypes.ReportTypesRepo
import com.silkysys.driver.domain.reportIssue.reportTypes.entity.ReportTypesEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ReportTypesRepoImpl @Inject constructor(private val apiService: ApiService) : ReportTypesRepo {
    override suspend fun getReportTypes(): Flow<BaseResult<ReportTypesEntity, WrappedListResponse<ReportTypesResponse>>> {
       return flow {
          val response= apiService.getReportTypes()
           if (response.isSuccessful){
               var types= ArrayList<ReportTypesEntity.ReportTypes>()
                response.body()?.data?.forEach {
                    types.add(ReportTypesEntity.ReportTypes(it.id,it.image,it.icon,it.name))
                }
               emit(BaseResult.Success(ReportTypesEntity(types)))
           }else{
                val type= object : TypeToken<WrappedListResponse<ReportTypesResponse>>(){}.type
               val error : WrappedListResponse<ReportTypesResponse> =
               Gson().fromJson(response.errorBody()?.charStream(),type)
               error.status= response.code()
               emit(BaseResult.Error(error))
           }
       }
    }
}