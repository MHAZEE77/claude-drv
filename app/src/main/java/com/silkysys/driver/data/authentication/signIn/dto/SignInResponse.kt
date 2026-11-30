package com.silkysys.driver.data.authentication.signIn.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 5/24/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class SignInResponse(
    @SerializedName("token")
    val token: String,
    @SerializedName("tenant")
    val tenant: String
    )