package com.silkysys.driver.domain.authentication.verifyCode.entity

import android.os.Message
import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Parcelize
data class VerifyCodeEntity(
    val message: String
): Parcelable