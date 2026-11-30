package com.silkysys.driver.domain.tasks.timeline

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.tasks.timeline.dto.TimelineResponse
import com.silkysys.driver.data.tasks.timeline.request.TimelineRequestBody
import com.silkysys.driver.domain.tasks.timeline.entity.TimelineEntity
import kotlinx.coroutines.flow.Flow

interface GetTimelineRepo {

    suspend fun getTimeline(taskId: Int): Flow<BaseResult<TimelineEntity, WrappedListResponse<TimelineResponse>>>
}