package com.silkysys.driver.domain.reportIssue.reportsHistory.entity

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class ReportsHistoryEntity(
     val opened: ArrayList<Opened>,
     val closed: ArrayList<Closed>,
     val resolved: ArrayList<Resolved>

){
     data class Opened(
          val id: Int,
          val issueName: String?,
          val description: String?,
          val imageUrl: String?,
          val created_at: String?
     )
     data class Closed(
          val id: Int,
          val issueName: String?,
          val description: String?,
          val imageUrl: String?,
          val created_at: String?
     )
     data class Resolved(
          val id: Int,
          val issueName: String?,
          val description: String?,
          val imageUrl: String?,
          val created_at: String?
     )
}