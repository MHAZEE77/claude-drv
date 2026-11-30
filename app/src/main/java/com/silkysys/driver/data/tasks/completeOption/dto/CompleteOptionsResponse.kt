package com.silkysys.driver.data.tasks.completeOption.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 8/29/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
 data class CompleteOptionsResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("parent_id")
    val parent_id: Int,
    @SerializedName("fields")
    val fields: ArrayList<Fields>) {
   data class Fields(
       @SerializedName("name")
        val name: String,
       @SerializedName("type")
        val type: String

   )
  }