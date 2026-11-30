package com.silkysys.driver.data.tasks.completeStatus.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 8/29/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class CompleteStatusResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("code")
    val code: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("type")
    val type: String
)