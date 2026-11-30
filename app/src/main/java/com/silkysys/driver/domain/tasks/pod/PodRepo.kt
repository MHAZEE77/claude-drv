package com.silkysys.driver.domain.tasks.pod

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.tasks.pod.dto.PodResponse
import com.silkysys.driver.domain.tasks.pod.entity.PodEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 8/21/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface PodRepo {
    suspend fun getPodSetting(taskId: Int): Flow<BaseResult<PodEntity,WrappedListResponse<PodResponse>>>
}