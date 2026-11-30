package com.silkysys.driver.data.base

import com.google.gson.annotations.SerializedName

data class WrappedResponse<T> (
    @SerializedName("message") var message : String,
    @SerializedName("status") var status : Int,
    @SerializedName("error") var error : String ,
    @SerializedName("data") var data : T? = null
)
data class WrappedListResponse<T> (
    @SerializedName("message") var message : String,
    @SerializedName("state") var status : Int,
    @SerializedName("errors") var errors : String,
    @SerializedName("data") var data : List<T>? = null
)