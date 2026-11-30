package com.silkysys.driver.data.authentication.dashboard.dto

import com.google.gson.annotations.SerializedName
import java.sql.Driver

/**
 *
 * Created by: Mahmoud Ibrahim on 10/22/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class DashboardResponse (
    @SerializedName("info")
    val info: Info,
    @SerializedName("statistics")
    val statistics: Statistics,
    @SerializedName("today_task_list")
    val todayTasks: ArrayList<Tasks>
    ) {
    data class Info(
        @SerializedName("driver")
        val driver: Driver,
        @SerializedName("vehicle")
        val vehicle: Vehicle?,
        @SerializedName("today_task_list")
        val todayTasks: ArrayList<Tasks>
        ) {
        data class Driver(
            @SerializedName("name")
            val name: String?,
            @SerializedName("image")
            val image: String?,
            @SerializedName("is_available")
            val isAvailable: Int?
        )
        data class Vehicle(
            @SerializedName("name")
            val name: String?,
            @SerializedName("model")
            val model: String?,
            @SerializedName("pedometer")
            val pedometer: String?
        )
    }
    data class Statistics(
      @SerializedName("total_orders")
      val total_orders: Int?,
      @SerializedName("total_trips")
      val total_trips: Int?,
      @SerializedName("total_issues")
      val total_issues: Int?,
      @SerializedName("total_coh")
      val total_coh: String?,

      /*** this was changed from Double to String Due to casting issues in Arabic language
      @SerializedName("total_coh")
      val total_coh: Double?,
      */

    )
    data class Tasks(
        @SerializedName("id")
        val id: Int?,
        @SerializedName("type")
        val type: String?,
        @SerializedName("status")
        val status: String?,
        @SerializedName("pickup_address")
        val pickup_address: String?,
        @SerializedName("delivery_address")
        val delivery_address: String?,
        @SerializedName("code")
        val full_name: String?,
        @SerializedName("cod_amount")
        val cost: String?,
        @SerializedName("time_unit")
        val timeUnit: String?,
        @SerializedName("distance_unit")
        val distanceUnit: String?,
        @SerializedName("estimate_time")
        val estimateTime: String?,
        @SerializedName("estimate_distance")
        val estimateDistance: String?,
        @SerializedName("pieces_count")
        val count: Int
    )
}