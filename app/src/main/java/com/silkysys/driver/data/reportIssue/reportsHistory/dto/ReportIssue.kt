package com.silkysys.driver.data.reportIssue.reportsHistory.dto

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class ReportIssue(
    var id: Int,
    var name: String,
    var image_url: String? = null
//    var drawable    : Int
) : Parcelable