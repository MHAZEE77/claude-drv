package com.silkysys.driver.domain.tasks.pod.entity

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

/**
 *
 * Created by: Mahmoud Ibrahim on 8/21/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Parcelize
data class PodEntity(
    val Pods: List<POD>
    ):Parcelable {
    @Parcelize
    data class POD(
        val id: Int,
        val type: String?,
        val required: Int,
        val value: String?,
        val option: String?,
        val optionString: String?,
        val imageUrl: String?,
        val transType: String?,
    ) : Parcelable
}