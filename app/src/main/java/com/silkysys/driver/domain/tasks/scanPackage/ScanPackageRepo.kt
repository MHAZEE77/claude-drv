package com.silkysys.driver.domain.tasks.scanPackage

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.scanPackage.dto.ScanPackageRequest
import com.silkysys.driver.data.tasks.scanPackage.dto.ScanPackageResponse
import com.silkysys.driver.domain.tasks.scanPackage.entity.ScanPackageEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 5/20/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface ScanPackageRepo {
    suspend fun scanPackage(scanPackageRequest: ScanPackageRequest):
            Flow<BaseResult<ScanPackageEntity, WrappedResponse<ScanPackageResponse>>>
}