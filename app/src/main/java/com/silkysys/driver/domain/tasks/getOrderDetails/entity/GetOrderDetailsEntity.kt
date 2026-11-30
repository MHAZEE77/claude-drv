package com.silkysys.driver.domain.tasks.getOrderDetails.entity

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

/**
 *
 * Created by: Mahmoud Ibrahim on 5/14/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

data class GetOrderDetailsEntity(
    val id: Int,
    val code: String,
    val distance: String,
    val distanceUnit: String,
    val time: String,
    val address: CustomerLocation,
    val startTime: String?,
    val endTime: String?,
    val phone: String,
    val status: String,
    val customerName: String,
    val packagesCount: Int,
    val rates: Int,
    val packages: List<Packages>,
    val amount:Double?=null
){
    data class CustomerLocation(
            val address: String
    )
    data class Packages(
        val id: Int,
        val code: String,
        val weight: String,
        val length: String,
        val width: String,
        val height: String,
        val category: String,
        val unit: String,
        val shipment: Int,
        val isLoaded: String,
        val items: List<Items>
    ){
        data class Items(
            val name: String,
            val quantity: Int
        )
    }
}