package com.silkysys.driver.data.deliverySheet.showDeliverySheet.dto
import com.google.gson.annotations.SerializedName
/**
 *
 * Created by: Mahmoud Ibrahim on 7/17/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class GetDeliverySheetResponse(
    @SerializedName("pending")
    val pending: List<Pending>,
    @SerializedName("assigned")
    val assigned: List<Assigned>,
    @SerializedName("confirmed")
    val confirmed: List<Confirmed>,
    @SerializedName("can_accept")
    val canAccept: Int
) {
    data class Pending(
        @SerializedName("id")
        val id: Int,
        @SerializedName("code")
        val code: String,
        @SerializedName("pieces")
        val pieces: String,
        @SerializedName("status")
        val status: String,
        @SerializedName("created_at")
        val created_at: String
    )
    data class Assigned(
        @SerializedName("id")
        val id: Int,
        @SerializedName("code")
        val code: String,
        @SerializedName("pieces")
        val pieces: String,
        @SerializedName("status")
        val status: String,
        @SerializedName("created_at")
        val created_at: String
    )
    data class Confirmed(
        @SerializedName("id")
        val id: Int,
        @SerializedName("code")
        val code: String,
        @SerializedName("pieces")
        val pieces: String,
        @SerializedName("status")
        val status: String,
        @SerializedName("created_at")
        val created_at: String
    )
}
