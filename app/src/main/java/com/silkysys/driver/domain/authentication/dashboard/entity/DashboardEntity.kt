package com.silkysys.driver.domain.authentication.dashboard.entity

/**
 *
 * Created by: Mahmoud Ibrahim on 10/22/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class DashboardEntity(
    val info: Info,
    val statistics: Statistics,
    val todayTasks: ArrayList<Tasks>
){
    data class Info(
        val driver: Driver,
        val vehicle: Vehicle?
    ) {
        data class Driver(
            val name: String?,
            val image: String?,
            val isAvailable: Int?,
        )
        data class Vehicle(
            val name: String?,
            val model: String?,
            val pedometer: String?
        )
    }
     data class Tasks(
         val id: Int?,
         val type: String?,
         val status: String?,
         val pickupAddress: String?,
         val deliveryAddress: String?,
         val fullName: String?,
         val codeAmount: String?,
         val distanceUnit: String?,
         val estimateTime: String?,
         val estimateDistance: String?,
         val timeUnit: String?,
         val piecesCount: Int
    )
    data class Statistics(
        val total_orders: Int?,
        val total_trips: Int?,
        val total_issues: Int?,
        val coh: String?,

        /*** this was changed from Double to String Due to casting issues for numbers in Arabic language
        val coh: Double?,
        */
)
}