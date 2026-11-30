package com.silkysys.driver.data.tasks.completeTask.dto

import com.google.gson.annotations.SerializedName
import okhttp3.MultipartBody

/**
 *
 * Created by: Mahmoud Ibrahim on 8/30/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class CompleteTaskRequest(
    @SerializedName("latitude")
    val latitude: String,
    @SerializedName("longitude")
    val longitude: String,
    @SerializedName("time")
    val time: String,
    @SerializedName("cash_received")
    val cashReceived: String,
    @SerializedName("pods")
    val pods: Pods,
    @SerializedName("remark")
    val remark: Remark
    ) {
    data class Pods(
        @SerializedName("otp_code")
        val otpCode: String?,
        @SerializedName("photo_id")
        val photo_id: MultipartBody.Part?,
        @SerializedName("picture")
        val picture: MultipartBody.Part?,
        @SerializedName("signature")
        val signature: MultipartBody.Part?,
    )

    data class Remark(
        @SerializedName("id")
        val id: Int,
        @SerializedName("keys")
        val keys: ArrayList<Keys>
    ) {
        data class Keys(
            @SerializedName("name")
            val name: String,
            @SerializedName("value")
            val value: String
        )
    }
}