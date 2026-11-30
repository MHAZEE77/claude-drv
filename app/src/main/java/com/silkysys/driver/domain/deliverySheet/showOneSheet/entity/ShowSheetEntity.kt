package com.silkysys.driver.domain.deliverySheet.showOneSheet.entity

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

/**
 *
 * Created by: Mahmoud Ibrahim on 7/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Parcelize
data class ShowSheetEntity (
     val id : Int,
     val code: String,
     val pieces : Int,
     val status: String,
     val created_at: String,
     val sheetPieces: List<SheetPieces>
    ): Parcelable {
    @Parcelize
        data class SheetPieces(
             val code: String,
        ): Parcelable
}