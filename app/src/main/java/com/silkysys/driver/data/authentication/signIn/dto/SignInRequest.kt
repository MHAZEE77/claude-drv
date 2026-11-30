package com.silkysys.driver.data.authentication.signIn.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 5/24/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class SignInRequest(
    @SerializedName("username")
    private val username: String,
    @SerializedName("password")
    private val password: String,
    @SerializedName("device_token")
    private val deviceToken: String
)