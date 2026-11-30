package com.silkysys.driver.domain.deliverySheet.showDeliverySheet.entity

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
/**
 *
 * Created by: Mahmoud Ibrahim on 7/17/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

@Parcelize
data class ShowDeliverySheetEntity(
     val pending: List<Pending>,
     val assigned: List<Assigned>,
     val confirmed: List<Confirmed>,
     val canAccept: Int?
): Parcelable {

    @Parcelize
    data class Pending(
        val id: Int,
        val code: String,
        val pieces: String,
        val status: String,
        val created_at: String
    ): Parcelable

    @Parcelize
    data class Assigned(
        val id: Int,
        val code: String,
        val pieces: String,
        val status: String,
        val created_at: String
    ): Parcelable

    @Parcelize
    data class Confirmed(
        val id: Int,
        val code: String,
        val pieces: String,
        val status: String,
        val created_at: String
    ): Parcelable
}
