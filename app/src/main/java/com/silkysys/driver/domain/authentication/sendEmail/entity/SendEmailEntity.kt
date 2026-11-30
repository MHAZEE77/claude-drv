package com.silkysys.driver.domain.authentication.sendEmail.entity

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Parcelize
data class SendEmailEntity(
   val message: String
): Parcelable