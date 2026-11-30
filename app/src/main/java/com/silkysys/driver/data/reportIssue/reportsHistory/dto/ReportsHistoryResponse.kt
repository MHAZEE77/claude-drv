package com.silkysys.driver.data.reportIssue.reportsHistory.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class ReportsHistoryResponse(
    @SerializedName("opened")
    val opened: ArrayList<Opened>,
    @SerializedName("closed")
    val closed: ArrayList<Closed>,
    @SerializedName("resolved")
    val resolved: ArrayList<Resolved>){
        data class Opened(
            @SerializedName("id")
            val id: Int,
            @SerializedName("issue_name")
            val issueName: String?,
            @SerializedName("description")
            val description: String?,
            @SerializedName("image_url")
            val imageUrl: String?,
            @SerializedName("created_at")
            val created_at: String?
        )
    data class Closed(
        @SerializedName("id")
        val id: Int,
        @SerializedName("issue_name")
        val issueName: String?,
        @SerializedName("description")
        val description: String?,
        @SerializedName("image_url")
        val imageUrl: String?,
        @SerializedName("created_at")
        val created_at: String?
    )
    data class Resolved(
        @SerializedName("id")
        val id: Int,
        @SerializedName("issue_name")
        val issueName: String?,
        @SerializedName("description")
        val description: String?,
        @SerializedName("image_url")
        val imageUrl: String?,
        @SerializedName("created_at")
        val created_at: String?
    )
}