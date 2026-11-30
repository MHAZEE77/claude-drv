package com.silkysys.driver.domain.tasks.allTasks.entity

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.silkysys.driver.data.tasks.allTasks.dto.GetTasksResponse
import kotlinx.android.parcel.Parcelize

/**
 *
 * Created by: Mahmoud Ibrahim on 8/7/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Parcelize
data class GetTasksEntity(
    val openTasksList: List<OpenTasks>,
    val completedTasksList: List<CompletedTasks>,
    val canceledTasksList: List<CanceledTasks>
) : Parcelable {
    @Parcelize
    data class OpenTasks(
        val orders: List<TripOrdersEntity> = listOf(),
        val tripId: Int,
        val slot: String ? ,
        val date: String ?,
        val code: String ? ,
        val status: String ? ,

        ) : Parcelable

    @Parcelize
    data class TripOrdersEntity(
        val id: Int,
        val code: String?,
        val fullName: String?,
        val piecesCount: Int?,
        val status: String?,
        val type: String?,
        val pickupAddress: String?,
        val deliveryAddress: String?,
        val startTime: String?,
        val startDate: String?,
        val endTime: String?,
        val endDate: String?,
        val codAmount: String?
    ) : Parcelable

    @Parcelize
    data class CompletedTasks(
        val orders: List<TripOrdersEntity> = listOf(),
        val tripId: Int  ,
        val slot: String? ,
        val date: String? ,
        val code: String?,
        val status: String? ,
    ) : Parcelable
    @Parcelize
    data class CanceledTasks(
        val orders: List<TripOrdersEntity> = listOf(),
        val tripId: Int  ,
        val slot: String? ,
        val date: String? ,
        val code: String?,
        val status: String? ,
    ) : Parcelable
}