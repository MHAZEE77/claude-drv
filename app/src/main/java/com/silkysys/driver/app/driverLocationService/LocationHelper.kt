package com.silkysys.driver.app.driverLocationService

import android.content.Context
import android.location.LocationManager
import android.util.Log

class LocationHelper(private val context: Context) {
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    fun requestLocationUpdates(driverId: Int?) {
        Log.d("CallLocation", "RequestLocation")
        try {
            // Request location updates from the GPS provider.
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    10000,
                    10f,
                    MyLocationListener(context,driverId!!)
                )
            } else {
                Log.e(TAG, "GPS provider is not enabled.")
            }
        } catch (ex: SecurityException) {
            Log.e(TAG, "Location permission not granted.")
        }
    }

    companion object {
        private const val TAG = "LocationHelper"
    }
}
