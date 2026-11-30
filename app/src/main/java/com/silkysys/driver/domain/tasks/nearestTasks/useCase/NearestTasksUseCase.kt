package com.silkysys.driver.domain.tasks.nearestTasks.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.nearestTasks.dto.NearestTasksResponse
import com.silkysys.driver.domain.tasks.nearestTasks.NearestTasksRepo
import com.silkysys.driver.domain.tasks.nearestTasks.entity.NearestTasksEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 9/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class NearestTasksUseCase @Inject constructor(private val nearestTasksRepo: NearestTasksRepo){
    suspend fun getNearestTasks( lat: Double, lng: Double): Flow<BaseResult<NearestTasksEntity, WrappedResponse<NearestTasksResponse>>> {
        return nearestTasksRepo.getNearestTasks(lat,lng)
    }
}