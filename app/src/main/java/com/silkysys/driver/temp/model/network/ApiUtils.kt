package com.silkysys.driver.temp.model.network

import android.content.Context

object ApiUtils  {

    fun getService(context: Context): ApiEndpoints {
        return RetrofitClient.getClient(context, ApiController.baseURL).create(ApiEndpoints::class.java)
    }
}