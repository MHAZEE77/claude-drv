package com.silkysys.driver.data.tasks.startTask.dto

import com.google.gson.annotations.SerializedName

data class StartTaskResponse(
	@field:SerializedName("duration")
	val duration: String? = null,

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("distance")
	val distance: String? = null,

	@field:SerializedName("distance_unit")
	val distance_unit: String? = null,

	@SerializedName("estimate_distance")
	val estimateDistance: Double,

	@field:SerializedName("price")
	val price: String? = null,

	@field:SerializedName("pieces_count")
	val piecesCount: Int? = null,

	@field:SerializedName("destination")
	val destination: Destination? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("source")
	val source: Source? = null,

	@field:SerializedName("current_location")
	val currentLocation: CurrentLocation? = null
)

data class Source(

	@field:SerializedName("address")
	val address: String? = null,

	@field:SerializedName("lng")
	val lng: String? = null,

	@field:SerializedName("lat")
	val lat: String? = null
)

data class Destination(

	@field:SerializedName("address")
	val address: String? = null,

	@field:SerializedName("lng")
	val lng: String? = null,

	@field:SerializedName("lat")
	val lat: String? = null
)

data class CurrentLocation(

	@field:SerializedName("address")
	val address: String? = null,

	@field:SerializedName("lng")
	val lng: String? = null,

	@field:SerializedName("lat")
	val lat: String? = null
)
