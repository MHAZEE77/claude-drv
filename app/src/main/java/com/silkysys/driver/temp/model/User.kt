package com.silkysys.driver.temp.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class User(
    var id: Int,
    var username: String? = "",
    var first_name: String? = "",
    var last_name: String? = "",
    var phone: String? = "",
    var countryCode: String? = "966",
    var email: String? = "",
    var image: String? = "",
    var address: String? = "",
    var is_available: Int = 0,
    var vehicle: Vehicle? = null
): Parcelable