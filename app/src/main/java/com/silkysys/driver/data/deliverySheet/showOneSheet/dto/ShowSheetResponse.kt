package com.silkysys.driver.data.deliverySheet.showOneSheet.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 7/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class ShowSheetResponse (
        @SerializedName("id")
        val id : Int,
        @SerializedName("code")
        val code: String,
        @SerializedName("pieces")
        val pieces : Int,
        @SerializedName("status")
        val status: String,
        @SerializedName("created_at")
        val created_at: String,
        @SerializedName("delivery_sheet_pieces")
        val sheetPieces: List<SheetPieces>
        ){
        data class SheetPieces(
                @SerializedName("id")
                 val id : Int,
                @SerializedName("code")
                 val code: String,
                @SerializedName("shipment")
                 val shipment: String
        )
}