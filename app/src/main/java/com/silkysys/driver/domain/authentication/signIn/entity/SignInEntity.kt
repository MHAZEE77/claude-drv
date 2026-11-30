package com.silkysys.driver.domain.authentication.signIn.entity

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

/**
 *
 * Created by: Mahmoud Ibrahim on 5/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Parcelize
data class SignInEntity(
     val token:String,
     val tenant: String
):Parcelable