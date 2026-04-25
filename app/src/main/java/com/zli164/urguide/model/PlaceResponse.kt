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
    @SerializedName("formatted_address")
    val address: String?,
    val geometry: Geometry
)

data class Geometry(
    val location: Location
)

data class Location(
    val lat: Double,
    val lng: Double
)