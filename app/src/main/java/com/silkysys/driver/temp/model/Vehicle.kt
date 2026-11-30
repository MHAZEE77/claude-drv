package com.silkysys.driver.temp.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class Vehicle(
    var id: Int,
    var maker: String? = null,
    var model: String? = null,
    var year: String? = null,
    var image: String? = null,
    var license_plate: String? = null,
    var color: String? = null,
    var fuel_consumption_avg: String? = null,
    var mileage: String? = null
): Parcelable