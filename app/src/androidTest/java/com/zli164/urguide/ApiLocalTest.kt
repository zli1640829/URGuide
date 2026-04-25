package com.zli164.urguide

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.gson.Gson
import com.zli164.urguide.model.PlaceResponse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.InputStreamReader

@RunWith(AndroidJUnit4::class)
class LocalDataTest {

    @Test
    fun testReadJsonFromAssetsLogsToCat() {

        val context = InstrumentationRegistry.getInstrumentation().targetContext

        val inputStream = context.assets.open("rochester_poi.json")
        val reader = InputStreamReader(inputStream)

        val gson = Gson()
        val response = gson.fromJson(reader, PlaceResponse::class.java)

        reader.close()

        assertNotNull("Response should not be Null,", response)
        assertTrue("Local data list should not be empty.", response.results.isNotEmpty())

        // output to Logcat
        Log.d("LOCAL_TEST", "successfully ${response.results.size} places")
        response.results.forEach { place ->
            Log.d(
                "API_TEST_SUCCESS",
                "name: ${place.name}, rate: ${place.rating ?: "none"}, loc: ${place.geometry.location.lat}, ${place.geometry.location.lng}"
            )
        }
    }
}