package com.silkysys.driver.data.tasks.rateTask.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 8/30/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class RateTaskRequest(
    @SerializedName("delivery_task_id")
    val taskId: Int,
    @SerializedName("value")
    val value: String,
    @SerializedName("comment")
    val comment: String
)