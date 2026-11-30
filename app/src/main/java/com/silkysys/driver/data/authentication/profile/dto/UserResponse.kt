package com.silkysys.driver.data.authentication.profile.dto

import com.google.gson.annotations.SerializedName
import com.silkysys.driver.temp.model.Vehicle

/**
 *
 * Created by: Mahmoud Ibrahim on 5/30/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class UserResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String?,
    @SerializedName("first_name")
    val firstName: String?,
    @SerializedName("last_name")
    val lastName: String?,
    @SerializedName("image")
    val image: String?,
    @SerializedName("email")
    val email: String?,
    @SerializedName("phone")
    val phone: String?,
    @SerializedName("country_code")
    val countryCode: String?,
    @SerializedName("address")
    val address: String?,
    @SerializedName("username")
    val username: String?,
    @SerializedName("vehicle_details")
    val vehicle: Vehicle? ){
    data class Vehicle(
        @SerializedName("model")
        val model: String?,
        @SerializedName("maker")
        val maker: String?,
        @SerializedName("license_plate")
        val licensePlate: String?,
        @SerializedName("start_date")
        val startDate: String?,
        @SerializedName("end_date")
        val endDate: String?,
        @SerializedName("handover_date")
        val handoverDate: String?
        )
    }