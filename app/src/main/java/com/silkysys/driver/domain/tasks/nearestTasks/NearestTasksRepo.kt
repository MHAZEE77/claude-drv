package com.silkysys.driver.domain.tasks.nearestTasks

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.nearestTasks.dto.NearestTasksResponse
import com.silkysys.driver.domain.tasks.nearestTasks.entity.NearestTasksEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 9/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface NearestTasksRepo {
    suspend fun getNearestTasks( lat: Double, lng: Double):
            Flow<BaseResult<NearestTasksEntity, WrappedResponse<NearestTasksResponse>>>
}