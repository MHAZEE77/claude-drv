package com.silkysys.driver.domain.performance.showPerformance.entity

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

/**
 *
 * Created by: Mahmoud Ibrahim on 10/4/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Parcelize
 data class PerformanceEntity(
     val tasksCount: Int,
     val tasks: Tasks,
     val payment: Payment
    ): Parcelable {
        @Parcelize
        data class Tasks(
            val completed: Int,
            val canceled: Int,
            val arrived: Int,
            val started: Int,
            val assigned: Int,
            val unassigned: Int
        ): Parcelable
        @Parcelize
        data class Payment(
            val pos: String,
            val cod: String
        ): Parcelable
    }