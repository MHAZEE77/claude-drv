package com.silkysys.driver.domain.tasks.taskDetails.entity

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

/**
 *
 * Created by: Mahmoud Ibrahim on 8/10/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Parcelize
data class TaskDetailsEntity(
    val id: Int,
    val fullName: String?,
    val piecesCount: Int,
    val status: String?,
    val type: String?,
    val pickupAddress: String?,
    val deliveryAddress: String?,
    val startTime: String?,
    val startDate: String?,
    val endTime: String?,
    val endDate: String?,
    val codAmount: String?,
    val code:String?,
    val phone: String?,
    val pieces: ArrayList<String>?
    ): Parcelable