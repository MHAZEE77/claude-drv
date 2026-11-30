package com.silkysys.driver.data.deliverySheet.confirmSheet.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 7/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class ConfirmSheetRequest(
    @SerializedName("code")
    val code: String,
    @SerializedName("pieces")
    val pieces: MutableSet<String>
)