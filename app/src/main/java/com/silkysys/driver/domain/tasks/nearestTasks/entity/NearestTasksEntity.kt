package com.silkysys.driver.domain.tasks.nearestTasks.entity

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

/**
 *
 * Created by: Mahmoud Ibrahim on 9/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Parcelize
data class NearestTasksEntity(
    val canStart: Boolean,
    val trips: ArrayList<Trips>
) : Parcelable {
    @Parcelize
    data class Trips(
        val id: Int,
        val code: String,
        val status: String,
        val departureTime: String?,
        val endTime: String,
        val totalOrders: Int,
        val orders: List<Orders>
    ) : Parcelable {
        @Parcelize
        class Orders(
            val id:Int,
            val code: String,
            val quantity: Int,
            val codAmount: String,
            val status: String,
            val deliveryAddress: String,
            val latitude: String,
            val longitude: String,
            val estmiatedDeliveryTime: String,
            val estimatedDeliveryDistance: String
        ) : Parcelable
    }
}
