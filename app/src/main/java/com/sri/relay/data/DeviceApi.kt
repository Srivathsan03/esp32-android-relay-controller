package com.sri.relay.data

import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface DeviceApi {

    @POST("wifi/config")
    suspend fun configureWifi(
        @Body request: WifiConfigRequest
    ): ResponseBody

    @GET("relay")
    suspend fun updateState(
        @Query("state") state: String
    ): String

    @GET("relay/status")
    suspend fun getStatus(): String
}