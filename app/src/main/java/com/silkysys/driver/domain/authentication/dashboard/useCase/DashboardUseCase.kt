package com.silkysys.driver.domain.authentication.dashboard.useCase

import com.silkysys.driver.data.authentication.dashboard.dto.DashboardResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.dashboard.DashboardRepo
import com.silkysys.driver.domain.authentication.dashboard.entity.DashboardEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 10/22/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class DashboardUseCase @Inject constructor(private val dashboardRepo: DashboardRepo){
    suspend fun showDashboard(): Flow<BaseResult<DashboardEntity,WrappedResponse<DashboardResponse>>>{
        return dashboardRepo.showDashboard()
    }
}