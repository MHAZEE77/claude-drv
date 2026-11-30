package com.silkysys.driver.data.tasks.cancelTask.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 8/15/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class CancelTaskRequest(
    @SerializedName("latitude")
    val latitude: String,
    @SerializedName("longitude")
    val longitude: String,
    @SerializedName("time")
    val time: String,
    @SerializedName("remark_id")
    val remarkId: String,
    @SerializedName("remark_value")
    val remarkValue: String
)