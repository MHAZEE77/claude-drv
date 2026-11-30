package com.silkysys.driver.temp.services

import android.Manifest
import android.annotation.SuppressLint
import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.Location
import android.os.*
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.android.gms.location.*
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.main.tasks.activity.MainActivity
import com.silkysys.driver.temp.model.UpdateLocation
import com.silkysys.driver.temp.model.network.ApiUtils
import com.silkysys.driver.app.utility.Utility
import io.realm.Realm
import io.realm.kotlin.where
import okhttp3.FormBody
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.FileWriter
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class BackgroundLocationService : Service() {

    /**
     * Binder class
     *
     * @author Hussein Omar
     * @Mrklbsha
     */
    inner class LocationServiceBinder : Binder() {
        val service: BackgroundLocationService
            get() = this@BackgroundLocationService
    }

    /*
     * Static properties of BackgroundLocationService
     */
    companion object {
        val TAG: String = BackgroundLocationService::class.java.simpleName
        const val NOTIFICATION_CHANNEL_ID = "notification_channel_id"
        const val NOTIFICATION_Service_CHANNEL_ID = "service_channel"
        const val FOREGROUND_SERVICE_ID = 313
        const val fastestInterval: Long = 60 * 1000  /* 60 sec */
        const val updateInterval : Long = 90 * 1000  /* 90 sec */
        const val broadcastLocationUpdateAction: String = "LocationUpdated"
        const val broadcastKalmanLocationUpdateAction: String = "PredictLocation"
    }

    /*
     * Data model hold the recorded location and battery level
     */
    private val data: BackgroundLocationFactory = BackgroundLocationFactory()

    /*
     * Kalman filters are used to optimally estimate the variables of
     * interests when they can't be measured directly,
     * but an indirect measurement is available.
     * They are also used to find the best estimate
     * of states by combining measurements from various sensors
     * in the presence of noise
     */
    private var kalmanFilter: Kalman = Kalman(3f)

    /*
     * indicates how to behave if the service is killed
     */
    private var startMode: Int = START_STICKY

    /*
     * interface for clients that bind
     */
    private var binder: LocationServiceBinder =
        LocationServiceBinder()

    /*
     * indicates whether onRebind should be used
     */
    private var allowRebind: Boolean = true

    /*
     * determine if the location manager updating location
     */
    private var isLocationManagerUpdatingLocation: Boolean = false

    /*
     * time in millis seconds when location update have started
     */
    private var runStartTimeInMillis: Long = 0

    /*
     * is start logging location coordinator
     */
    private var isLogging: Boolean = false

    /*
     * indicates the current location speed
     */
    private var currentSpeed: Float = 0.0f // meters per second

    /*
     * Max Speed Report
     */
    private val maxSpeedReport: Float = 33.3333f // 120.0 meters per second

    /*
     * Idle report time in minutes
     */
    private val idleReportTimeInMinutes: Long = 10 // 10 minutes

    /*
     * Idle time in millis
     */
    private var idleTimeInMillis: Long = 0

    /*
     * Idle Speed meters per second
     */
    private val idleSpeed: Float =  1.5f // 1.5 meters per second, which is 5.4 kilometer per hour

    /*
     * location callback object to determine
     * how to handle location update
     */
    private lateinit var locationCallback: LocationCallback


    override fun onCreate() {
        // The service is being created
        Log.d(TAG, "onCreate")
        // location call back
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                // update location
                onLocationChanged(locationResult.lastLocation!!)
            }
        }
        // build foreground notification
        buildNotification()
        // register receiver
        registerReceiver(this.batteryInfoReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // The service is starting, due to a call to startService()
        super.onStartCommand(intent, flags, startId)
        Log.d(TAG, "onStartCommand")
        return startMode
    }

    override fun onBind(intent: Intent): IBinder {
        // A client is binding to the service with bindService()
        Log.d(TAG, "onBind")
        return binder
    }

    override fun onUnbind(intent: Intent): Boolean {
        // All clients have unbound with unbindService()
        Log.d(TAG, "onUnbind")
        return allowRebind
    }

    override fun onRebind(intent: Intent) {
        // A client is binding to the service with bindService(),
        // after onUnbind() has already been called
        Log.d(TAG, "onRebind ")
    }

    override fun onDestroy() {
        // The service is no longer used and is being destroyed
        Log.d(TAG, "onDestroy")
        terminateService()
        super.onDestroy()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        //This is where we detect the app is being killed, thus stop service.
        Log.d(TAG, "onTaskRemoved")
        terminateService()
        super.onTaskRemoved(rootIntent)
    }

    // Terminate service
    private fun terminateService() {
        stopUpdatingLocation()
        stopForeground(true)
        stopSelf()
    }

    /*
    * Build Foreground Notification
    * */
    private fun buildNotification() {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent =
            PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE)
        val builder: NotificationCompat.Builder =
            NotificationCompat.Builder(this, NOTIFICATION_Service_CHANNEL_ID)
                .setSmallIcon(R.drawable.logo_dark)
                .setContentIntent(pendingIntent)
                .setContentTitle(applicationContext.getString(R.string.update_location))
                .setContentText(applicationContext.getString(R.string.update_current_location))
        var notification = builder.build()

        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                NOTIFICATION_Service_CHANNEL_ID,
                getString(R.string.sync_service),
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.description = TAG
            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
            notification = Notification.Builder(
                this,
                NOTIFICATION_Service_CHANNEL_ID
            )
                .setContentTitle(applicationContext.getString(R.string.update_location))
                .setContentText(applicationContext.getString(R.string.update_current_location))
                .setSmallIcon(R.drawable.logo_dark)
                .setContentIntent(pendingIntent)
                .build()
        }
        startForeground(FOREGROUND_SERVICE_ID, notification)
    }

    fun startUpdatingLocation() {
        Log.d(TAG, "start updating location")
        // check if location is updating
        if (isLocationManagerUpdatingLocation) { return }

        // location request
        val request = LocationRequest().apply {
            interval = updateInterval
            fastestInterval = Companion.fastestInterval
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }

        // FusedLocationProviderClient client
        val client: FusedLocationProviderClient =
            LocationServices.getFusedLocationProviderClient(this)
        // check permission
        val permission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        // check if permission granted
        if (permission == PackageManager.PERMISSION_GRANTED) { // Request location updates and when an update is
            // received, store the location in Firebase
            // clear location logs
            data.clearLocationLogs()
            // clear battery level
            data.clearBatteryLevelLogs()
            // is location manager updating location to true
            isLocationManagerUpdatingLocation = true
            // time in millis seconds
            runStartTimeInMillis = SystemClock.elapsedRealtimeNanos() / 1000000
            // idle Time In Millis
            idleTimeInMillis = runStartTimeInMillis
            // request location update
            client.requestLocationUpdates(request, locationCallback, Looper.myLooper())
            // add GPS status listener
        }
    }

    fun stopUpdatingLocation() {
        Log.d(TAG, "stop updating location")
        // check if location is updating
        if (isLocationManagerUpdatingLocation) {
            isLocationManagerUpdatingLocation = false
            val client: FusedLocationProviderClient =
                LocationServices.getFusedLocationProviderClient(this)
            client.removeLocationUpdates(locationCallback)
        }
    }

    fun startLogging() {
        Log.d(TAG, "start logging location")
        isLogging = true
    }

    fun stopLogging() {
        Log.d(TAG, "stop logging location")
        if (data.locationList.size > 1 && data.batteryLevelArray.size > 1) {
            val elapsedTimeInSeconds =
                ((SystemClock.elapsedRealtimeNanos() / 1000000) - runStartTimeInMillis) / 1000
            var totalDistanceInMeters = 0f
            for (i in 0 until data.locationList.size - 1) {
                totalDistanceInMeters += data.locationList[i]
                    .distanceTo(data.locationList[i + 1])
            }
            val batteryLevelStart: Int = data.batteryLevelArray[0]
            val batteryLevelEnd: Int =
                data.batteryLevelArray[data.batteryLevelArray.size - 1]
            val batteryLevelScaledStart: Float = data.batteryLevelScaledArray[0]
            val batteryLevelScaledEnd: Float =
                data.batteryLevelScaledArray[data.batteryLevelScaledArray.size - 1]
            // save location logs
            saveLog(
                elapsedTimeInSeconds,
                totalDistanceInMeters.toDouble(),
                data.gpsCount,
                batteryLevelStart,
                batteryLevelEnd,
                batteryLevelScaledStart,
                batteryLevelScaledEnd
            )
        }
        isLogging = false
    }


    fun onLocationChanged(newLocation: Location) {
        Log.i(
            TAG,
            "lat = " + newLocation.latitude + " long = " + newLocation.longitude +
                    " time " + Utility.getCurrentTime()
        )
        // increase gps count
        data.gpsCount.plus(1)
        // check if is logging location
        if (isLogging) {
            if (filterAndAddLocation(newLocation)) {
                if (currentSpeed > maxSpeedReport) {
                    requestReportSpeed(newLocation)
                    Log.d(TAG, "exceed max speed limit - max speed is = $maxSpeedReport, current speed is = $currentSpeed, at time ${Utility.getCurrentTime()}")
                }
                if (currentSpeed <= idleSpeed) {
                    val currentTimeInMillis = SystemClock.elapsedRealtimeNanos() / 1000000
                    val differentiate = currentTimeInMillis - idleTimeInMillis
                    val differentiateInMinutes = differentiate / 60000
                    if (differentiateInMinutes > idleReportTimeInMinutes) {
                        requestIdealAtLocation(newLocation)
                        Log.d(TAG, "Been Idle at location - idle report time is = $idleReportTimeInMinutes, current idle time = $differentiateInMinutes, at time ${Utility.getCurrentTime()}")
                        idleTimeInMillis = SystemClock.elapsedRealtimeNanos() / 1000000
                    }
                } else {
                    idleTimeInMillis = SystemClock.elapsedRealtimeNanos() / 1000000
                }

            }
        }
        val intent = Intent(broadcastLocationUpdateAction)
        intent.putExtra("location", newLocation)
        LocalBroadcastManager.getInstance(application).sendBroadcast(intent)
    }

    @SuppressLint("NewApi")
    private fun getLocationAge(newLocation: Location): Long {
        return (SystemClock.elapsedRealtimeNanos() / 1000000) - (newLocation.elapsedRealtimeNanos / 1000000)
    }


    private fun filterAndAddLocation(location: Location): Boolean {
        val age: Long = getLocationAge(location)
        if (age > 3 * 1000) { //more than 3 seconds
            Log.d(TAG, "Location is old")
            data.oldLocationList.add(location)
            return false
        }
        if (location.accuracy <= 0) {
            Log.d(TAG, "Latitidue and longitude values are invalid.")
            data.noAccuracyLocationList.add(location)
            return false
        }

        //setAccuracy(newLocation.getAccuracy());
        val horizontalAccuracy = location.accuracy
        if (horizontalAccuracy > 100) { //100 meters filter
            Log.d(TAG, "Accuracy is too low.")
            data.inaccurateLocationList.add(location)
            return false
        }

        /* Kalman Filter */
        val elapsedTimeInMillis = (location.elapsedRealtimeNanos / 1000000) - runStartTimeInMillis!!
        val QValue = if (currentSpeed == 0.0f) {
            3.0f //3 meters per second
        } else {
            currentSpeed // meters per second
        }
        kalmanFilter.Process(
            location.latitude,
            location.longitude,
            location.accuracy,
            elapsedTimeInMillis,
            QValue
        )
        val predictedLat: Double = kalmanFilter.get_lat()
        val predictedLng: Double = kalmanFilter.get_lng()
        val predictedLocation =
            Location("") //provider name is unnecessary
        predictedLocation.latitude = predictedLat
        predictedLocation.longitude = predictedLng
        predictedLocation.bearing = location.bearing
        predictedLocation.speed = currentSpeed
        val predictedDeltaInMeters = predictedLocation.distanceTo(location)
        if (predictedDeltaInMeters > 60) {
            Log.d(
                TAG,
                "Kalman Filter detects mal GPS, we should probably remove this from track"
            )
            kalmanFilter.consecutiveRejectCount += 1
            if (kalmanFilter.consecutiveRejectCount > 3) {
                kalmanFilter =
                    Kalman(3f) //reset Kalman Filter if it rejects more than 3 times in raw.
            }
            data.kalmanNGLocationList.add(location)
            return false
        } else {
            kalmanFilter.consecutiveRejectCount = 0
        }

        /* Notify predicted location to UI */
        val intent = Intent(broadcastKalmanLocationUpdateAction)
        intent.putExtra("location", predictedLocation)
        LocalBroadcastManager.getInstance(application).sendBroadcast(intent)
        Log.d(TAG, "Location quality is good enough, Bearing: ${predictedLocation.bearing}, Speed: ${predictedLocation.speed}")
        currentSpeed = location.speed
        data.locationList.add(location)

        location.apply {
            requestUpdateLocation(
                latitude.toString(),
                longitude.toString(),
                time.toString(),
                altitude.toString(),
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) speedAccuracyMetersPerSecond.toString() else "0",
                bearing.toString(),
                speed.toString()
            )
        }

        return true
    }

    /* Data Logging */
    @Synchronized
    fun saveLog(
        timeInSeconds: Long,
        distanceInMeters: Double,
        gpsCount: Int,
        batteryLevelStart: Int,
        batteryLevelEnd: Int,
        batteryLevelScaledStart: Float,
        batteryLevelScaledEnd: Float
    ) {
        val fileNameDateTimeFormat =
            SimpleDateFormat("yyyy_MMdd_HHmm")
        val filePath = (getExternalFilesDir(null)!!.absolutePath + "/"
                + fileNameDateTimeFormat.format(Date()) + "_battery" + ".csv")
        Log.d(TAG, "saving to $filePath")
        var fileWriter: FileWriter? = null
        try {
            fileWriter = FileWriter(filePath, false)
            fileWriter.append("Time,Distance,GPSCount,BatteryLevelStart,BatteryLevelEnd,BatteryLevelStart(/${data.batteryScale}),BatteryLevelEnd(/${data.batteryScale})\n")
            val record =
                "$timeInSeconds,$distanceInMeters,$gpsCount,$batteryLevelStart,$batteryLevelEnd,$batteryLevelScaledStart,$batteryLevelScaledEnd\n"
            fileWriter.append(record)
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            if (fileWriter != null) {
                try {
                    fileWriter.close()
                } catch (ioe: IOException) {
                    ioe.printStackTrace()
                }
            }
        }
    }

    /* Battery Consumption */
    private val batteryInfoReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctxt: Context, intent: Intent) {
            val batteryLevel = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val batteryLevelScaled = batteryLevel / scale.toFloat()
            data.batteryLevelArray.add(Integer.valueOf(batteryLevel))
            data.batteryLevelScaledArray.add(java.lang.Float.valueOf(batteryLevelScaled))
            data.batteryScale = scale
        }
    }

    private fun requestUpdateLocation(
        latitude: String,
        longitude: String,
        timestamp: String,
        altitude: String,
        speed_accuracy: String,
        degrees: String,
        speed: String
    ) {
        
        Realm.getDefaultInstance().executeTransactionAsync {realm ->
            val updateLocation = UpdateLocation(
                latitude,
                longitude,
                timestamp,
                altitude,
                speed_accuracy,
                degrees,
                speed
            )
            realm.copyToRealm(updateLocation)
        }

        doUpdateLocationRequestAPi()

    }

    private fun doUpdateLocationRequestAPi() {
        Realm.getDefaultInstance().executeTransactionAsync{ bgRealm ->
            val results = bgRealm.where<UpdateLocation>().findAll()
            val json = JsonObject()
            val arrayJson = JsonArray()

            for (value in results ) {
                val map = JsonObject()
                map.addProperty("latitude", value.latitude)
                map.addProperty("longitude", value.longitude)
                map.addProperty("timestamp", value.timestamp)
                map.addProperty("altitude", value.altitude)
                map.addProperty("speed_accuracy", value.speed_accuracy)
                map.addProperty("degrees", value.degrees)
                map.addProperty("speed", value.speed)
                arrayJson.add(map)
            }

            json.add("locations", arrayJson)
            Log.i(TAG, json.toString())
            ApiUtils.getService(applicationContext).bulkUpdateLocation(json).enqueue(object :
                Callback<ResponseBody> {
                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {}
                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                    val result = if (response.isSuccessful) {
                        response.body()!!.string()
                    } else {
                        response.errorBody()!!.string()
                    }

                    val jsonObject = JSONObject(result)
                    val status = jsonObject.getInt("status")
                    if (status in 200..299) {
                        val realm = Realm.getDefaultInstance()
                        realm.beginTransaction()
                        realm.where<UpdateLocation>().findAll()
                            .deleteAllFromRealm()
                        realm.commitTransaction()
                    }
                }
            })

        }
    }

    private fun requestReportSpeed(location: Location) {

        val metadata = JSONObject()
        metadata.put("speed", location.speed.toString())
        metadata.put("time", location.time.toString())

        val formBuilder = FormBody.Builder()
        formBuilder.add("latitude", location.latitude.toString())
        formBuilder.add("longitude", location.longitude.toString())
        formBuilder.add("type", "1")
        formBuilder.add("metadata", metadata.toString())

        val formBody = formBuilder.build()

        ApiUtils.getService(applicationContext).reportBehavior(formBody).enqueue(object :
            Callback<ResponseBody> {
            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {}
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {}
        })
    }

    private fun requestIdealAtLocation(location: Location) {

        val metadata = JSONObject()
        metadata.put("time", location.time.toString())

        val formBuilder = FormBody.Builder()
        formBuilder.add("latitude", location.latitude.toString())
        formBuilder.add("longitude", location.longitude.toString())
        formBuilder.add("type", "2")
        formBuilder.add("metadata", metadata.toString())

        val formBody = formBuilder.build()

        ApiUtils.getService(applicationContext).reportBehavior(formBody).enqueue(object :
            Callback<ResponseBody> {
            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {}
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {}
        })
    }
}

