package com.silkysys.driver.data.tasks.completeTask.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 8/30/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class CompleteTaskResponse(
    @SerializedName("trip_id")
    val tripId: Int
)