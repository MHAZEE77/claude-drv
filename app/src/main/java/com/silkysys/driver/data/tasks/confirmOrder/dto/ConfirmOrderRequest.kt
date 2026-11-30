package com.silkysys.driver.data.tasks.confirmOrder.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 5/20/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class ConfirmOrderRequest (

    @SerializedName("task_id")
    val taskId: Int,
    @SerializedName("pieces_codes")
    val packagesCodes: ArrayList<String>
)