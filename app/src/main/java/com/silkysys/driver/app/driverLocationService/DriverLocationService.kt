package com.silkysys.driver.app.driverLocationService

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.main.tasks.activity.MainActivity
import com.silkysys.driver.temp.services.BackgroundLocationService

/**
 *
 * Created by: Mahmoud Ibrahim on 7/30/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class DriverLocationService : Service() {

    override fun onDestroy() {
        super.onDestroy()
        // Stop the foreground service and remove the notification
        stopForeground(Service.STOP_FOREGROUND_REMOVE)
        // Clean up any other resources here
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val driverId = intent?.getIntExtra("driverId", 0)
        buildNotification()
        val  locationHelper = LocationHelper(applicationContext)
        locationHelper.requestLocationUpdates(driverId)
        // Continue with your service logic
        return START_STICKY // or other appropriate return value
    }
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
    private fun buildNotification() {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent =
            PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE)
        val builder: NotificationCompat.Builder =
            NotificationCompat.Builder(this,
                BackgroundLocationService.NOTIFICATION_Service_CHANNEL_ID
            )
                .setSmallIcon(R.drawable.logo_dark)
                .setContentIntent(pendingIntent)
                .setContentTitle(applicationContext.getString(R.string.update_location))
                .setContentText(applicationContext.getString(R.string.update_current_location))
        var notification = builder.build()

        val channel = NotificationChannel(
            BackgroundLocationService.NOTIFICATION_Service_CHANNEL_ID,
            getString(R.string.sync_service),
            NotificationManager.IMPORTANCE_HIGH
        )
        channel.description = BackgroundLocationService.TAG
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
        notification = Notification.Builder(
            this,
            BackgroundLocationService.NOTIFICATION_Service_CHANNEL_ID
        )
            .setContentTitle(applicationContext.getString(R.string.update_location))
            .setContentText(applicationContext.getString(R.string.update_current_location))
            .setSmallIcon(R.drawable.logo_dark)
            .setContentIntent(pendingIntent)
            .build()
        startForeground(BackgroundLocationService.FOREGROUND_SERVICE_ID, notification)
    }

}