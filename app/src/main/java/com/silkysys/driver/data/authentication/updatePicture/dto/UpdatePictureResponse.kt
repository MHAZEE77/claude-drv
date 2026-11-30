package com.silkysys.driver.data.authentication.updatePicture.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 6/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class UpdatePictureResponse(
    @SerializedName("image_url")
    val image: String
)