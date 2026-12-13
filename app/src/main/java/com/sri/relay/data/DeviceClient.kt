package com.sri.relay.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit

object DeviceClient {

    private const val PROVISIONING_BASE_URL = "http://192.168.4.1/"
    private const val BASE_URL = "http://sri-esp32.local/"

    val http by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    val provisioningApi: DeviceApi by lazy {
        Retrofit.Builder()
            .baseUrl(PROVISIONING_BASE_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .addConverterFactory(ScalarsConverterFactory.create())
            .build()
            .create(DeviceApi::class.java)
    }

    val api: DeviceApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(http)
            .addConverterFactory(ScalarsConverterFactory.create())
            .build()
            .create(DeviceApi::class.java)
    }
}
