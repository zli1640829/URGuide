package com.zli164.urguide

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.zli164.urguide.model.Place
import com.zli164.urguide.model.PlaceResponse
import com.zli164.urguide.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.InputStreamReader

class MainViewModel(application: Application) : AndroidViewModel(application) {

    // developer mode: default true (local)
    private val _isLocalMode = MutableStateFlow(true)
    val isLocalMode = _isLocalMode.asStateFlow()

    // place status list
    private val _places = MutableStateFlow<List<Place>>(emptyList())
    val places = _places.asStateFlow()

    init {
        refreshData()
    }

    fun toggleDataSource(isLocal: Boolean) {
        _isLocalMode.value = isLocal
        refreshData()
    }

    private fun refreshData() {
        viewModelScope.launch {
            try {
                if (_isLocalMode.value) {
                    _places.value = loadFromAssets()
                    Log.d("ViewModel", "load local data: ${_places.value.size} places")
                } else {
                    _places.value = loadFromApi()
                    Log.d("ViewModel", "load API data: ${_places.value.size} places")
                }
            } catch (e: Exception) {
                Log.e("ViewModel", "Error loading", e)
            }
        }
    }

    private fun loadFromAssets(): List<Place> {
        val inputStream = getApplication<Application>().assets.open("rochester_poi.json")
        val reader = InputStreamReader(inputStream)
        val response = Gson().fromJson(reader, PlaceResponse::class.java)
        reader.close()
        return response.results
    }

    private suspend fun loadFromApi(): List<Place> {
        val apiKey = BuildConfig.MAPS_API_KEY
        val response = RetrofitClient.apiService.searchPlaces(
            query = "University of Rochester landmark",
            apiKey = apiKey
        )
        return response.results
    }
}