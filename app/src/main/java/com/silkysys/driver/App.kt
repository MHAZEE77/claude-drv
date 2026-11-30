package com.silkysys.driver


//import com.silkysys.driver.temp.viewModel.AppViewModel
import android.app.Application
import android.content.Intent
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.silkysys.driver.app.driverLocationService.DriverLocationService
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class App: Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(applicationContext)

    }
}