package com.silkysys.driver.data.tasks.nearestTasks.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 9/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class NearestTasksResponse(
    @SerializedName("are_picked")
    val canStart: Boolean,
    @SerializedName("trips")
    val allTrips:List<Trips>) {
    data class Trips(
        @SerializedName("id")
        val id: Int,
        @SerializedName("code")
        val code: String,
        @SerializedName("status")
        val status: String,
        @SerializedName("delivery_date")
        val departureTime: String,
        @SerializedName("end_time")
        val endTime: String,
        @SerializedName("total_orders")
        val totalOrders: Int,
        val orders: List<Orders>
    ) {
        class Orders(
            @SerializedName("id")
            val id: Int,
            @SerializedName("code")
            val code: String,
            @SerializedName("quantity")
            val quantity: Int,
            @SerializedName("cod_amount")
            val codAmount: String,
            @SerializedName("status")
            val status: String,
            @SerializedName("delivery_address")
            val deliveryAddress: String,
            @SerializedName("latitude")
            val latitude: String,
            @SerializedName("longitude")
            val longitude: String,
            @SerializedName("estmiated_delivery_time")
            val estmiatedDeliveryTime: String,
            @SerializedName("estimated_delivery_distance")
            val estimatedDeliveryDistance: String
        )
    }
}