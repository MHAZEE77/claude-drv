package com.silkysys.driver.data.tasks.collectItems.dto

import com.google.gson.annotations.SerializedName

data class CollectItemsResponse(
    @field:SerializedName("message")
    val message: String? = null,

    @field:SerializedName("status")
    val status: String? = null
)
