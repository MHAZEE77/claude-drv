package com.silkysys.driver.data.reportIssue.reportTypes.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class ReportTypesResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("icon")
    val icon: String,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("image_url")
    val image: String
)