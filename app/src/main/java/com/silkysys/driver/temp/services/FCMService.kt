package com.silkysys.driver.temp.services

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.silkysys.driver.R
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.activity.DeliverySheetActivity
import com.silkysys.driver.app.utility.SavePref

class FCMService : FirebaseMessagingService()
{
    private val CHANNEL_ID: String = "silkysys.driver"
    private val TAG = "FCMService"

    override fun onNewToken(p0: String) {
        super.onNewToken(p0)
        Log.d("FCMService", "on New Token : $p0")
        SavePref(applicationContext).deviceToken = p0
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

     override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        if (remoteMessage.notification != null ){

        Log.d(TAG, "From: ${remoteMessage.from}")
        remoteMessage.data.isNotEmpty().let {
            Log.d(TAG, "Message data payload: " + remoteMessage.data)
            val data = remoteMessage.data
            val code = data["notification_code"]
            val title = data["title"] ?: "Silky Systems"
            val message = data["message"] ?: "NOTIFICATION"
            val body = data["body"]
            if (ActivityCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED){

                    with(NotificationManagerCompat.from(this)) {
                    notify(0, notificationBuilder(title, message).build())

                }
            }
        }
            remoteMessage.notification?.let {
                Log.d(TAG, "Message Notification Body: ${it.body}")
            }
        }


    }

    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = getString(R.string.channel_name)
            val descriptionText = getString(R.string.channel_description)
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }

            // Register the channel with the system
            val notificationManager: NotificationManager =
                    getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

      private fun notificationBuilder(title: String, content: String) :NotificationCompat.Builder {

        val intent = Intent(this, DeliverySheetActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        return NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.logo_dark)
                .setContentTitle(title)
                .setContentText(content)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
    }


}