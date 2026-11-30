package com.silkysys.driver.data.tasks.pod.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 8/21/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

data class PodResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("type")
    val type: String?,
    @SerializedName("required")
    val required: Int,
    @SerializedName("value")
    val value: String?,
    @SerializedName("option")
    val option: String?,
    @SerializedName("option_string")
    val optionString: String?,
    @SerializedName("image_url")
    val imageUrl: String?,
    @SerializedName("trans_type")
    val transType: String?,
)