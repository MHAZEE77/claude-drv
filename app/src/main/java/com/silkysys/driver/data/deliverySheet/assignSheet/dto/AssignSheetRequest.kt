package com.silkysys.driver.data.deliverySheet.assignSheet.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 7/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class AssignSheetRequest(
    @SerializedName("code")
    val code: String
)