package com.silkysys.driver.data.tasks.allTasks.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 8/7/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

data class GetTasksResponse(
    @SerializedName("opened")
    val openTasks: List<OpenTasks>,
    @SerializedName("completed")
    val completedList: List<CompletedTasks>,
    @SerializedName("canceled")
    val canceledList: List<CanceledTasks>
) {

    data class CanceledTasks(
        val orders:List<TripOrders> = listOf(),
        @SerializedName("trip_id")
        val tripId: Int,
        @SerializedName("slot")
        val slot: String?,
        @SerializedName("date")
        val date: String?,
        @SerializedName("code")
        val code: String?,
        @SerializedName("status")
        val status: String?,
    )
    data class OpenTasks(
        val orders:List<TripOrders> = listOf(),
        @SerializedName("trip_id")
        val tripId: Int,
        @SerializedName("slot")
        val slot: String?,
        @SerializedName("date")
        val date: String?,
        @SerializedName("code")
        val code: String?,
        @SerializedName("status")
        val status: String?,
    ) {
        data class Pieces(
            val pieceCode: String?
        )
    }

    data class TripOrders(
        @SerializedName("id")
        val id: Int,
        @SerializedName("code")
        val code: String?,
        @SerializedName("full_name")
        val fullName: String?,
        @SerializedName("pieces_count")
        val piecesCount: Int?,
        @SerializedName("status")
        val status: String?,
        @SerializedName("type")
        val type: String?,
        @SerializedName("pickup_address")
        val pickupAddress: String?,
        @SerializedName("delivery_address")
        val deliveryAddress: String?,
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
        @SerializedName("pieces")
        val pieces: List<OpenTasks.Pieces>
    )

    data class CompletedTasks(
        val orders:List<TripOrders> = listOf(),
        @SerializedName("trip_id")
        val tripId: Int,
        @SerializedName("slot")
        val slot: String?,
        @SerializedName("date")
        val date: String?,
        @SerializedName("code")
        val code: String?,
        @SerializedName("status")
        val status: String?,
    ) {

    }
}