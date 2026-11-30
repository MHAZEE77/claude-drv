package com.silkysys.driver.domain.authentication.signIn.entity

import com.google.gson.annotations.SerializedName

data class LogoutResponse(
    @SerializedName("message") val message: String? = null
)

data class LogoutEntity(val message: String)