package com.zli164.urguide.model

import com.google.gson.annotations.SerializedName

// outer-layer JSON API returns
data class PlaceResponse(
    val results: List<Place> = emptyList(),
    val status: String,

    val error_message: String?
)

// information of the specific location
data class Place(
    val name: String,
    val rating: Double?,
    val category: String? = "Unknown",
    val photoUrl: String? = null,
    @SerializedName("formatted_address")
    val address: String?,
    val geometry: Geometry,
    val photos: List<Photo>? = null
)

data class Geometry(
    val location: Location
)

data class Location(
    val lat: Double,
    val lng: Double
)

data class Photo(
    @SerializedName("photo_reference")
    val photoReference: String
)