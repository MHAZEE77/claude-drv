package com.silkysys.driver.data.tasks.timeline.dto

import com.google.gson.annotations.SerializedName

data class TimelineResponse(
    @SerializedName("name")
    val name: String,
    @SerializedName("date")
    val date: String,
    @SerializedName("username")
    val userName: String?,
    @SerializedName("order_code")
    val orderCode: String?,
    @SerializedName("notes")
    val notes: String?
)
