package com.zli164.urguide

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.zli164.urguide.model.Place
import com.zli164.urguide.model.PlaceResponse
import com.zli164.urguide.model.Review
import com.zli164.urguide.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.InputStreamReader
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import me.xdrop.fuzzywuzzy.FuzzySearch
import android.content.Context
import androidx.compose.runtime.Composable
import com.google.gson.reflect.TypeToken
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch



class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("ur_guide_prefs", Context.MODE_PRIVATE)
    private val _isLocalMode = MutableStateFlow(prefs.getBoolean("is_local_mode", true))
    private val _reviewsMap = MutableStateFlow<Map<String, List<Review>>>(loadReviewsFromPrefs())
    val isLocalMode = _isLocalMode.asStateFlow()

    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("is_dark_mode", false))
    val isDarkMode = _isDarkMode.asStateFlow()

    private val _language = MutableStateFlow(prefs.getString("language", "English") ?: "English")
    val language = _language.asStateFlow()

    private val _allPlaces = MutableStateFlow<List<Place>>(emptyList())

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _places = MutableStateFlow<List<Place>>(emptyList())
    val places = _places.asStateFlow()

    private val _userName = MutableStateFlow(prefs.getString("user_name", "default") ?: "default")
    val userName = _userName.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        applyFilter()
    }

    fun toggleDataSource(isLocal: Boolean) {
        _isLocalMode.value = isLocal
        prefs.edit().putBoolean("is_local_mode", isLocal).apply() // save to local
        refreshData()
    }

    fun setUserName(name: String) {
        _userName.value = name
        prefs.edit().putString("user_name", name).commit()
    }

    fun setDarkMode(isDark: Boolean) {
        _isDarkMode.value = isDark
        prefs.edit().putBoolean("is_dark_mode", isDark).apply()
    }

    fun setLanguage(lang: String) {
        _language.value = lang
        prefs.edit().putString("language", lang).apply()
    }
    private fun applyFilter() {
        // first according to category
        val filteredByCategory = if (_selectedCategory.value == "All") {
            _allPlaces.value
        } else {
            _allPlaces.value.filter { it.category == _selectedCategory.value }
        }

        val finalPlaces = if (_searchQuery.value.isBlank()) {
            filteredByCategory
        } else {
            filteredByCategory.filter { place ->
                val ratio = me.xdrop.fuzzywuzzy.FuzzySearch.partialRatio(_searchQuery.value.lowercase(), place.name.lowercase())
                ratio > 60
            }
        }

        // stick every place with comment in the database
        _places.value = finalPlaces.map { place ->
            val savedReviews = _reviewsMap.value[place.name] ?: emptyList()
            place.copy(reviews = savedReviews)
        }
    }

    private fun loadReviewsFromPrefs(): Map<String, List<Review>> {
        val json = prefs.getString("reviews_database", "{}")
        val type = object : TypeToken<Map<String, List<Review>>>() {}.type
        return Gson().fromJson(json, type) ?: emptyMap()
    }

    private fun saveReviewsToPrefs(map: Map<String, List<Review>>) {
        val json = Gson().toJson(map)
        prefs.edit().putString("reviews_database", json).apply()
    }
    fun submitReview(placeName: String, rating: Int, comment: String) {
        val currentMap = _reviewsMap.value.toMutableMap()
        val existingReviews = currentMap[placeName] ?: emptyList()

        val newReview = Review(
            author = _userName.value,
            rating = rating,
            text = comment
        )

        currentMap[placeName] = existingReviews + newReview
        _reviewsMap.value = currentMap
        saveReviewsToPrefs(currentMap)

        applyFilter()
    }
    init {
        refreshData()
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
        applyFilter()
    }


    private fun refreshData() {
        viewModelScope.launch {
            try {
                if (_isLocalMode.value) {
                    _allPlaces.value = loadFromAssets()
                    Log.d("ViewModel", "Loaded local data")
                } else {
                    _allPlaces.value = loadFromApi()
                    Log.d("ViewModel", "Loaded API data")
                }
                applyFilter()
            } catch (e: Exception) {
                Log.e("ViewModel", "Data loading error", e)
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

        return coroutineScope {
            // use async to send request the same time
            val diningDeferred = async { fetchAndTag("University of Rochester dining hall", apiKey, "Dining Hall") }
            val residenceDeferred = async { fetchAndTag("University of Rochester residence hall", apiKey, "Residence Hall") }
            val classDeferred = async { fetchAndTag("University of Rochester classroom", apiKey, "Class Room") }

            // combine the result
            val results = awaitAll(diningDeferred, residenceDeferred, classDeferred)

            // use flatten() to change from List<List<Place>> to List<Place>
            results.flatten()
        }
    }

    // ask API、tag、image URL
    private suspend fun fetchAndTag(query: String, apiKey: String, categoryTag: String): List<Place> {
        return try {
            val apiLangCode = if (_language.value == "中文") "zh-CN" else "en"

            val response = RetrofitClient.apiService.searchPlaces(query, apiKey, apiLangCode)
            // initial info
            response.results.map { place ->

                val realPhotoUrl = if (!place.photos.isNullOrEmpty()) {
                    val photoRef = place.photos[0].photoReference
                    "https://maps.googleapis.com/maps/api/place/photo?maxwidth=400&photo_reference=$photoRef&key=$apiKey"
                } else {
                    null
                }

                place.copy(
                    category = categoryTag,
                    photoUrl = realPhotoUrl
                )
            }
        } catch (e: Exception) {
            Log.e("ViewModel", "Failed to fetch category: $categoryTag", e)
            emptyList()
        }
    }

    @Composable
    fun translateCategory(category: String): String {
        return when (category) {
            "All" -> "全部 (All)"
            "Dining Hall" -> "餐厅 (Dining Hall)"
            "Class Room" -> "教学楼 (Class Room)"
            "Residence Hall" -> "宿舍 (Residence Hall)"
            else -> category
        }
    }


}