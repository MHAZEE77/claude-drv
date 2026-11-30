package com.silkysys.driver.data.authentication.updateProfile.dto

import com.google.gson.annotations.SerializedName
import okhttp3.MultipartBody

/**
 *
 * Created by: Mahmoud Ibrahim on 6/11/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

data class UpdateProfileRequest(
    @SerializedName("username")
     val userName: String?=null,
    @SerializedName("address")
    val address: String?=null,
    @SerializedName("phone")
    val phone: String?=null,
    @SerializedName("first_name")
    val firstName: String?=null,
    @SerializedName("last_name")
    val lastName: String?=null,
    @SerializedName("country_code")
    val countryCode: String,
    @SerializedName("country_symbol")
    val countrySymbol: String
)