package com.silkysys.driver.data.tasks.getOrderDetails.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 5/14/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class GetOrderDetailsResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("code")
    val code: String,
    @SerializedName("amount")
    val amount: Double,
    @SerializedName("packages_count")
    val packagesCount: Int,
    @SerializedName("packages")
    val packages: List<Packages>,
    @SerializedName("distance")
    val distance: String,
    @SerializedName("distance_unit")
    val distanceUnit: String,
    @SerializedName("time")
    val time: String,
    @SerializedName("customer_location")
    val customerLocation: CustomerLocation,
    @SerializedName("start_time")
    val startTime: String,
    @SerializedName("endTime")
    val endTime: String,
    @SerializedName("customer_phone")
    val phone: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("customer_name")
    val customerName: String,
    @SerializedName("rates")
    val rates: Int
    ){
    data class CustomerLocation(
        @SerializedName("address")
        val address: String
    )
    data class Packages(
        @SerializedName("id")
        val id: Int,
        @SerializedName("code")
        val code: String,
        @SerializedName("weight")
        val weight: String,
        @SerializedName("length")
        val length: String,
        @SerializedName("width")
        val width: String,
        @SerializedName("height")
        val height: String,
        @SerializedName("category")
        val category: String,
        @SerializedName("unit")
        val unit: String,
        @SerializedName("shipment")
        val shipment: Int,
        @SerializedName("status")
        val isLoaded: String,
        @SerializedName("items")
        val items: List<Items>
    ){
        data class Items(
        @SerializedName("name")
        val name: String,
        @SerializedName("quantity")
        val quantity: Int
      )
    }
}