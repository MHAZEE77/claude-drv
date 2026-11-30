package com.silkysys.driver.domain.tasks.startTask.entity

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class StartTaskEntity(
    val id: Int?,
    val duration: String?,
    val code: String?,
    val distance: String?,
    val distance_Unit: String?,
    val estimateDistance: Double,
    val price: String?,
    val piecesCount: Int?,
    val source:Source,
    val currentLocation:CurrentLocation,
    val destination:Destination
){
    data class Destination(
        val address: String?,
        val lng: String?,
        val lat:String
    )
    data class Source(
        val address: String?,
        val lng: String?,
        val lat:String
    )
    data class CurrentLocation(
        val address: String?,
        val lng: String?,
        val lat:String?
    )
}




