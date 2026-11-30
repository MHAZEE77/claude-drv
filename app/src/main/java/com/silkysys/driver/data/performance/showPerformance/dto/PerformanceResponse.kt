package com.silkysys.driver.data.performance.showPerformance.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 10/4/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class PerformanceResponse(
    @SerializedName("tasks_count")
    val tasksCount: Int,
    @SerializedName("tasks")
    val tasks: Tasks,
    @SerializedName("payment")
    val payment: Payment
){
    data class Tasks(
        @SerializedName("completed")
        val completed: Int,
        @SerializedName("canceled")
        val canceled: Int,
        @SerializedName("arrived")
        val arrived: Int,
        @SerializedName("started")
        val started: Int,
        @SerializedName("assigned")
        val assigned: Int,
        @SerializedName("unassigned")
        val unassigned: Int
    )
    data class Payment(
        @SerializedName("pos")
        val pos: String,
        @SerializedName("cod")
        val cod: String
    )
}