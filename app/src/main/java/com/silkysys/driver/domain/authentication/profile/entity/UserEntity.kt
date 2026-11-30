package com.silkysys.driver.domain.authentication.profile.entity

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

/**
 *
 * Created by: Mahmoud Ibrahim on 5/30/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Parcelize
class UserEntity(
    val id: Int,
    val name: String?,
    val firstName: String?,
    val lastName: String?,
    val image: String?,
    val email: String?,
    val phone: String?,
    val countryCode: String?,
    val address: String?,
    val username: String?,
    val imageURL: String?,
    val vehicle: Vehicle?
): Parcelable
{
    @Parcelize
    data class Vehicle(
        val model: String?,
        val maker: String?,
        val licensePlate: String?,
        val startDate: String?,
        val endDate: String?,
        val handoverDate: String?
    ): Parcelable
}
