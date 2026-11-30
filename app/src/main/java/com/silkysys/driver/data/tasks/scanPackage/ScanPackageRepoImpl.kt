package com.silkysys.driver.data.tasks.scanPackage

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.pod.dto.PodResponse
import com.silkysys.driver.data.tasks.scanPackage.dto.ScanPackageRequest
import com.silkysys.driver.data.tasks.scanPackage.dto.ScanPackageResponse
import com.silkysys.driver.domain.tasks.scanPackage.ScanPackageRepo
import com.silkysys.driver.domain.tasks.scanPackage.entity.ScanPackageEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/20/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ScanPackageRepoImpl @Inject constructor(private val apiService: ApiService): ScanPackageRepo {
    override suspend fun scanPackage(scanPackageRequest: ScanPackageRequest): Flow<BaseResult<ScanPackageEntity, WrappedResponse<ScanPackageResponse>>> {
        return flow {
            val response = apiService.scanPackage(scanPackageRequest)
            if (response.isSuccessful) {
                val message = response.message()
                val scanPackageEntity= ScanPackageEntity(message)
                emit(BaseResult.Success(scanPackageEntity))
            }else {
                val type= object : TypeToken<WrappedResponse<ScanPackageResponse>>(){}.type
                val error: WrappedResponse<ScanPackageResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}