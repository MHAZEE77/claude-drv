package com.silkysys.driver.domain.tasks.pod.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.tasks.pod.dto.PodResponse
import com.silkysys.driver.domain.tasks.pod.PodRepo
import com.silkysys.driver.domain.tasks.pod.entity.PodEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/21/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class PodUseCase @Inject constructor(private val podRepo: PodRepo){
    suspend fun getPodSetting(taskId: Int): Flow<BaseResult<PodEntity,WrappedListResponse<PodResponse>>> {
        return podRepo.getPodSetting(taskId)
    }
}