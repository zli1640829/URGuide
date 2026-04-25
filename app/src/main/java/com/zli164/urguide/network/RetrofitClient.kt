package com.zli164.urguide.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://maps.googleapis.com/"

    val apiService: PlacesApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            // GsonConverter convert JSON to what we can recognize
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PlacesApiService::class.java)
    }
}