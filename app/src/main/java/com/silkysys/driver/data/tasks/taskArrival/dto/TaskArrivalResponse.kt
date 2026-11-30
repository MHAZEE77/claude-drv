package com.silkysys.driver.data.tasks.taskArrival.dto

import com.google.gson.annotations.SerializedName
import com.silkysys.driver.data.tasks.startTask.dto.CurrentLocation
import com.silkysys.driver.data.tasks.startTask.dto.Destination
import com.silkysys.driver.data.tasks.startTask.dto.Source

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class TaskArrivalResponse(
    @field:SerializedName("duration")
    val duration: String? = null,

    @field:SerializedName("code")
    val code: String? = null,

    @field:SerializedName("distance")
    val distance: String? = null,

    @field:SerializedName("distance_unit")
    val distance_unit: String? = null,

    @SerializedName("estimate_distance")
    val estimateDistance: Double,

    @field:SerializedName("price")
    val price: String? = null,

    @field:SerializedName("pieces_count")
    val piecesCount: Int? = null,

    @field:SerializedName("destination")
    val destination: Destination? = null,

    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("source")
    val source: Source? = null,

    @field:SerializedName("current_location")
    val currentLocation: CurrentLocation? = null

)