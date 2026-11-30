package com.silkysys.driver.app.driverLocationService
import AccelerometerHandler
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationListener
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class MyLocationListener(private val context: Context, private val driverId: Int) : LocationListener {

    private val db = Firebase.firestore
    private val accelerometerHandler = AccelerometerHandler(context)

    override fun onLocationChanged(location: Location) {
        val speed = accelerometerHandler.getCurrentSpeedInKmh()
        val user = DriverLocationModel(location.latitude, location.longitude, 0f)

        val documentRef = db.collection("drivers").document(driverId.toString())
        try {
            documentRef.set(user).addOnSuccessListener {
                Log.d("CallLocationRe", "DocumentSnapshot successfully written!")
            }
                .addOnFailureListener { e ->
                    Log.e("CallLocationRe", "Error writing document", e)
                }
        } catch (e: Exception) {
            Log.e("CallLocationRe", "Exception during Firestore operation", e)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
        // Called when the provider status changes.
    }

    override fun onProviderEnabled(provider: String) {
        // Called when the user enables the provider.
    }

    override fun onProviderDisabled(provider: String) {
        showEnableLocationDialog()
        // Called when the user disables the provider.
    }

    private fun showEnableLocationDialog() {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
