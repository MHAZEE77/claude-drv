package com.silkysys.driver.data.tasks.exceptions.request

import com.google.gson.annotations.SerializedName

data class ExceptionReasonsRequest(
    @SerializedName("order_id")
    val orderId:Int ,

    @SerializedName("notes")
    val notes:String ,

    @SerializedName("reason_id")
    val reasonId:Int ,
)
