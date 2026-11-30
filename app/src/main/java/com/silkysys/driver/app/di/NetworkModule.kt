package com.silkysys.driver.app.di

import com.silkysys.driver.BuildConfig
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.app.utility.SavePref
import com.silkysys.driver.app.utility.Utility.generateIdempotencyKey
import dagger.Module
 import dagger.Provides
 import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 5/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideOkHttp(savePref: SavePref): OkHttpClient{
    val interceptor= HttpLoggingInterceptor()
    interceptor.setLevel(HttpLoggingInterceptor.Level.BODY)
    return OkHttpClient().newBuilder()
        .connectTimeout(1,TimeUnit.MINUTES)
        .readTimeout(80,TimeUnit.SECONDS)
        .writeTimeout(120,TimeUnit.SECONDS)
        .addInterceptor{ chain ->
            val original = chain.request()
            val request =original.newBuilder()
                .header("Accept", "application/json")
                .header("lang", savePref.language)
                .header("X-Tenant", savePref.tenant)
                .header("device_type", "Android")
//                .header("device_token", savePref.deviceToken)
                .header("Authorization", savePref.bearerAuthorization)
                .header("Idempotency-Key", generateIdempotencyKey())
                .build()
            chain.proceed(request)
        }.addInterceptor(interceptor)
        .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient):Retrofit{
        return Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
              .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService{
        return retrofit.create(ApiService::class.java)
    }

}