package com.silkysys.driver.data.tasks.cancelTask.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 8/15/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class CancelTaskResponse(
    @SerializedName("trip_id")
    val tripId: Int
    )