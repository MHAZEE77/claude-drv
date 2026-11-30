package com.silkysys.driver.data.tasks.taskDetails.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 8/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
    data class TaskDetailsResponse(
        @SerializedName("id")
        val id: Int,
        @SerializedName("full_name")
        val fullName: String?,
        @SerializedName("pieces_count")
        val piecesCount: Int,
        @SerializedName("status")
        val status: String?,
        @SerializedName("type")
        val type: String?,
        @SerializedName("pickup_address")
        val pickupAddress: String,
        @SerializedName("delivery_address")
        val deliveryAddress: String,
        @SerializedName("start_time")
        val startTime: String?,
        @SerializedName("start_date")
        val startDate: String?,
        @SerializedName("end_time")
        val endTime: String?,
        @SerializedName("end_date")
        val endDate: String?,
        @SerializedName("cod_amount")
        val codAmount: String?,
        @SerializedName("code")
        val code: String,
        @SerializedName("phone")
        val phone: String,
        @SerializedName("pieces")
        val pieces: List<Pieces>
    ){
        data class Pieces(
            @SerializedName("code")
            val pieceCode: String?
        )
    }