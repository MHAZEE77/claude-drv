package com.silkysys.driver.data.authentication.sendEmail.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class SendEmailRequest(
    @SerializedName("email")
    val email: String
)