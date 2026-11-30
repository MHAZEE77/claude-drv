package com.silkysys.driver.data.tasks.timeline.request

import com.google.gson.annotations.SerializedName

data class TimelineRequestBody(
    @SerializedName("task_id")
    val taskId: Int
)
