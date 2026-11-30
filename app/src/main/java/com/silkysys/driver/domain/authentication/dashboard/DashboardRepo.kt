package com.silkysys.driver.domain.authentication.dashboard

import com.silkysys.driver.data.authentication.dashboard.dto.DashboardResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.dashboard.entity.DashboardEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 10/22/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface DashboardRepo {
    suspend fun showDashboard(): Flow<BaseResult<DashboardEntity,WrappedResponse<DashboardResponse>>>
}