package com.silkysys.driver.domain.vehicle.showVehicle.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 *
 * Created by: Mahmoud Ibrahim on 3/31/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Parcelize
data class ShowVehicleEntity(
                               val vehicleDetails: VehicleDetails,
                               val latestMeter: LatestMeter?,
                               val allMeters: List<Meters>,
                               val latestFuel: LatestFuel?,
                               val allFuel: List<Fuels>
): Parcelable {
    @Parcelize
    data class VehicleDetails(
        val maker: String?,
        val model: String?,
        val year: Int?,
        val licencePlate: String?,
        val startDate: String?,
        val endDate: String?,
        val handoverDate: String?
    ): Parcelable
    @Parcelize
    data class LatestMeter(
        val id: Int?,
        val value: Int?,
        val primaryMeter: String?,
        val meterRecorded: String?,
        val createdBy: String?,
        val timeAgo: String?
    ):Parcelable
    @Parcelize
    data class Meters(
        val id: Int?,
        val value: Int?,
        val primaryMeter: String?,
        val meterRecorded: String?,
        val createdBy: String?,
        val timeAgo: String?
    ):Parcelable
    @Parcelize
    data class LatestFuel(
        val id: Int?,
        val vehicleName: String?,
        val fuelUnit: String?,
        val primaryMeter: String?,
        val fuelValueBefore: String?,
        val addedFuel: String?,
        val mileage: Int?,
        val price: String?,
        val date: String?,
        val createdBy: String?,
        val timeAgo: String?
    ):Parcelable
    @Parcelize
    data class Fuels(
        val id: Int?,
        val vehicleName: String?,
        val fuelUnit: String?,
        val primaryMeter: String?,
        val fuelValueBefore: String?,
        val addedFuel: String?,
        val mileage: Int?,
        val price: String?,
        val date: String?,
        val createdBy: String?,
        val timeAgo: String?
    ):Parcelable
}