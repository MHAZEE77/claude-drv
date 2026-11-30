package com.silkysys.driver.data.vehicle.showVehicle.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 3/31/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class ShowVehicleResponse (
        @SerializedName("details")
        val vehicleDetails: VehicleDetails,
        @SerializedName("latest_meter")
        val latestMeter: LatestMeter?,
        @SerializedName("meters")
        val allMeters: List<Meters>,
        @SerializedName("latest_fuel")
        val latestFuel: LatestFuel?,
        @SerializedName("fuels")
        val allFuel: List<Fuels>
        ) {
    data class VehicleDetails(
        @SerializedName("maker")
        val maker: String?,
        @SerializedName("model")
        val model: String?,
        @SerializedName("year")
        val year: Int?,
        @SerializedName("licence_plate")
        val licencePlate: String?,
        @SerializedName("start_date")
        val startDate: String?,
        @SerializedName("end_date")
        val endDate: String?,
        @SerializedName("handover_date")
        val handoverDate: String?
    )
    data class LatestMeter(
        @SerializedName("id")
        val id: Int?,
        @SerializedName("value")
        val value: Int?,
        @SerializedName("primary_meter")
        val primaryMeter: String?,
        @SerializedName("meter_recorded")
        val meterRecorded: String?,
        @SerializedName("created_by")
        val createdBy: String?,
        @SerializedName("time_ago")
        val timeAgo: String?
    )
    data class Meters(
        @SerializedName("id")
        val id: Int?,
        @SerializedName("value")
        val value: Int?,
        @SerializedName("primary_meter")
        val primaryMeter: String?,
        @SerializedName("meter_recorded")
        val meterRecorded: String?,
        @SerializedName("created_by")
        val createdBy: String?,
        @SerializedName("time_ago")
        val timeAgo: String?
    )
    data class LatestFuel(
        @SerializedName("id")
        val id: Int?,
        @SerializedName("vehicle_name")
        val vehicleName: String?,
        @SerializedName("fuel_unit")
        val fuelUnit: String?,
        @SerializedName("primary_meter")
        val primaryMeter: String?,
        @SerializedName("Fuel_value_before")
        val fuelValueBefore: String?,
        @SerializedName("added_fuel")
        val addedFuel: String?,
        @SerializedName("mileage")
        val mileage: Int?,
        @SerializedName("price")
        val price: String?,
        @SerializedName("date")
        val date: String?,
        @SerializedName("created_by")
        val createdBy: String?,
        @SerializedName("time_ago")
        val timeAgo: String?
    )
    data class Fuels(
        @SerializedName("id")
        val id: Int?,
        @SerializedName("vehicle_name")
        val vehicleName: String?,
        @SerializedName("fuel_unit")
        val fuelUnit: String?,
        @SerializedName("primary_meter")
        val primaryMeter: String?,
        @SerializedName("Fuel_value_before")
        val fuelValueBefore: String?,
        @SerializedName("added_fuel")
        val addedFuel: String?,
        @SerializedName("mileage")
        val mileage: Int?,
        @SerializedName("price")
        val price: String?,
        @SerializedName("date")
        val date: String?,
        @SerializedName("created_by")
        val createdBy: String?,
        @SerializedName("time_ago")
        val timeAgo: String?
    )
}