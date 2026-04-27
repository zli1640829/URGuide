package com.zli164.urguide.network

import com.zli164.urguide.model.PlaceResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface PlacesApiService {
    // call Google Places Text Search API
    @GET("maps/api/place/textsearch/json")
    suspend fun searchPlaces(
        @Query("query") query: String,
        @Query("key") apiKey: String,
        @Query("language") languageCode: String
    ): PlaceResponse
}