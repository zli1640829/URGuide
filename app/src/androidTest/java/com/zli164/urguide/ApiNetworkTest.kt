package com.zli164.urguide

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.zli164.urguide.network.RetrofitClient
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ApiNetworkTest {

    @Test
    fun testPlacesApiCallLogsToCat() = runBlocking {
        // API Key
        val apiKey = com.zli164.urguide.BuildConfig.MAPS_API_KEY
        val response = RetrofitClient.apiService.searchPlaces(
            query = "University of Rochester landmark",
            apiKey = apiKey,
            languageCode = "en"
        )

        assertTrue("API should not return empty", response.results.isNotEmpty())

        // logcat output
        Log.d("API_TEST_SUCCESS", "get ${response.results.size} locations!")
        response.results.forEach { place ->
            Log.d(
                "API_TEST_SUCCESS",
                "name: ${place.name}, rate: ${place.rating ?: "none"}, loc: ${place.geometry.location.lat}, ${place.geometry.location.lng}"
            )
        }
    }
}