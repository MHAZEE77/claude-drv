package com.silkysys.driver.data.authentication.updateProfile.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 6/11/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class UpdateProfileResponse(
    @SerializedName("image")
    val image: String
)