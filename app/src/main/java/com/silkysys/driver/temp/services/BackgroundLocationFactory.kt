package com.silkysys.driver.temp.services

import android.location.Location
import java.util.ArrayList

class BackgroundLocationFactory {
    var locationList = ArrayList<Location>()
    var oldLocationList: ArrayList<Location> = ArrayList<Location>()
    var noAccuracyLocationList: ArrayList<Location> = ArrayList<Location>()
    var inaccurateLocationList: ArrayList<Location> = ArrayList<Location>()
    var kalmanNGLocationList: ArrayList<Location> = ArrayList<Location>()
    var batteryLevelArray: ArrayList<Int> = ArrayList<Int>()
    var batteryLevelScaledArray: ArrayList<Float> = ArrayList<Float>()
    var batteryScale: Int = 0
    var gpsCount: Int = 0

    fun clearLocationLogs() {
        gpsCount = 0
        locationList.clear()
        oldLocationList.clear()
        noAccuracyLocationList.clear()
        inaccurateLocationList.clear()
        kalmanNGLocationList.clear()
    }

    fun clearBatteryLevelLogs() {
        batteryLevelArray.clear()
        batteryLevelScaledArray.clear()
    }
}
