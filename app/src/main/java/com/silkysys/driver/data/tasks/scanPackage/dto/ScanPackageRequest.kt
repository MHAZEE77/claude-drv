package com.silkysys.driver.data.tasks.scanPackage.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 5/20/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class ScanPackageRequest(
    @SerializedName("task_id")
    val taskId: Int,
    @SerializedName("piece_code")
    val packageCodesL: String
)