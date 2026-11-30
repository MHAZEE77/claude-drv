package com.silkysys.driver.data.reportIssue.submitReport.dto

import com.google.gson.annotations.SerializedName
import okhttp3.MultipartBody

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class SubmitReportRequest(
    @SerializedName("issue_id")
    val issueId: Int,
    @SerializedName("description")
    val description: String,
    @SerializedName("image")
    val image: MultipartBody.Part
)