package com.silkysys.driver.data.authentication.verifyCode.dto

import com.google.gson.annotations.SerializedName

/**
*
* Created by: Mahmoud Ibrahim on 5/28/2023
* Email: mahmoudibrahiem57@gmail.com
*
**/
data class VerifyCodeRequest (
    @SerializedName("email")
    val email: String,
    @SerializedName("otp_code")
    val otp: String
    )