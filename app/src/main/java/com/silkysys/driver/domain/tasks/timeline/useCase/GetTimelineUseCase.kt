package com.silkysys.driver.domain.tasks.timeline.useCase

import com.silkysys.driver.data.tasks.timeline.request.TimelineRequestBody
import com.silkysys.driver.domain.tasks.timeline.GetTimelineRepo
import javax.inject.Inject

class GetTimelineUseCase @Inject constructor(private val getTimelineRepo: GetTimelineRepo) {
    suspend operator fun invoke(taskId: Int) =
        getTimelineRepo.getTimeline(taskId)
}