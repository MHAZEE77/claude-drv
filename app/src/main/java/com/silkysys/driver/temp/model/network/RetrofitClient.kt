package com.silkysys.driver.temp.model.network

import android.annotation.SuppressLint
import android.content.Context
import com.silkysys.driver.app.utility.SavePref
import com.silkysys.driver.app.utility.Utility.generateIdempotencyKey
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit


object RetrofitClient {
    var loggingInterceptor = HttpLoggingInterceptor()

    @SuppressLint("SuspiciousIndentation")
    fun getClient(context: Context, baseUrl: String): Retrofit {
        val savePref = SavePref(context)
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY)
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(1, TimeUnit.MINUTES)
            .readTimeout(80, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .addInterceptor {
                    chain ->
                val original = chain.request()
                val request = original.newBuilder()
                    .header("Accept", "application/json")
                    .header("Accept-Language", savePref.language)
                    .header("X-Tenant", savePref.tenant)
                    .header("Authorization", savePref.bearerAuthorization)
                    .header("Idempotency-Key", generateIdempotencyKey())
                   .method(original.method, original.body)
                    .build()
                chain.proceed(request)
             }.addInterceptor(loggingInterceptor)
            .build()
            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .build()
    }
}