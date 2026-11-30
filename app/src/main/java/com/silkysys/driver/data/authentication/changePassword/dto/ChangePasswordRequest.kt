package com.silkysys.driver.data.authentication.changePassword.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 6/7/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class ChangePasswordRequest(
    @SerializedName("current_password")
    val currentPassword: String,
    @SerializedName("password")
    val password: String,
    @SerializedName("password_confirmation")
    val passwordConfirmation: String
)