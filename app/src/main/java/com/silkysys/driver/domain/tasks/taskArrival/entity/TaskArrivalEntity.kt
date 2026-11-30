package com.silkysys.driver.domain.tasks.taskArrival.entity

import com.silkysys.driver.domain.tasks.startTask.entity.StartTaskEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class TaskArrivalEntity (
    val id: Int?,
    val message:String,
    val duration: String?,
    val code: String?,
    val distance: String?,
    val distance_Unit: String?,
    val estimateDistance: Double,
    val price: String?,
    val piecesCount: Int?,
    val source: StartTaskEntity.Source,
    val currentLocation: StartTaskEntity.CurrentLocation,
    val destination: StartTaskEntity.Destination
  )