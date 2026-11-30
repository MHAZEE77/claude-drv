package com.silkysys.driver.app.utility

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Context.LOCATION_SERVICE
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.location.Location
import android.location.LocationManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.RemoteViews
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.main.dashboard.activity.DashboardActivity
import com.silkysys.driver.app.authentication.signIn.activity.SignInActivity
import com.silkysys.driver.app.utility.Constants.ARRIVAL_NOTIFICATION_ID
import com.silkysys.driver.app.utility.Constants.ARRIVAL_NOTIFICATION_NAME
import com.silkysys.driver.app.utility.Constants.NOTIFICATION_ID
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.model.network.ApiUtils
import io.realm.Realm.getApplicationContext
import okhttp3.FormBody
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.random.Random

object Utility {

    fun isGPSActive(context: Context): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    }

    fun isLocationGrated(context: Context): Boolean {
        return (ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
                == PackageManager.PERMISSION_GRANTED)
    }

    fun getCurrentTime(): String {
        val data = Date()
        val dateFormat = "hh:mm aa"
        return DateFormat.format(dateFormat, data) as String
    }

    fun getCurrentDateTime(): String {
        val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd hh:mm:ss", Locale("en"))
        return dateTimeFormat.format(Date())
    }

    fun convertFromDrawableToBitmap(
        context: Context,
        width: Int,
        height: Int,
        imageId: Int
    ): Bitmap {
        val bitmapdraw = context.resources.getDrawable(imageId) as BitmapDrawable
        val b = bitmapdraw.bitmap
        return Bitmap.createScaledBitmap(b, dpToPx(width), dpToPx(height), false)
    }

    fun dpToPx(dp: Int): Int {
        return (dp * Resources.getSystem().displayMetrics.density).toInt()
    }

    fun makeBitmap(context: Context, text: String, desiredWidth: Int, desiredHeight: Int): Bitmap {
        val inflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val view = inflater.inflate(R.layout.marker_layout, null)
        val markerNumber = view.findViewById<TextView>(R.id.tv_markerNumber)
        markerNumber.text = text
        view.measure(
            View.MeasureSpec.makeMeasureSpec(desiredWidth, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(desiredHeight, View.MeasureSpec.EXACTLY)
        )
        val bitmap = Bitmap.createBitmap(desiredWidth, desiredHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        view.layout(0, 0, desiredWidth, desiredHeight)
        view.draw(canvas)
        return bitmap
    }

    fun changeLanguageDialog(context: Context) {
        val language = SavePref(context).language
        lateinit var dialog: AlertDialog
        val builder = AlertDialog.Builder(context)
        builder.setTitle(context.getString(R.string.change_language))
        var selectIndex = LocaleManager.getLocaleIndex(language) ?: 0
        builder.setSingleChoiceItems(LocaleManager.arrayLanguage, selectIndex) { _, i ->
            selectIndex = i
        }
        builder.setPositiveButton(context.getString(R.string.change)) { _, _ ->
            val selectedLanguage = LocaleManager.arrayFlag[selectIndex]
            if (language != selectedLanguage) {
                requestUpdateLocalization(context, selectedLanguage)
                LocaleManager.setNewLocale(context, selectedLanguage)

                val intent = Intent(context, DashboardActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                context.startActivity(intent)
            }
        }
        builder.setNegativeButton(context.getString(android.R.string.cancel)) { _, _ -> }
        dialog = builder.create()
        dialog.show()
    }

    fun setStatusBar(context: Activity, color: Int) {

        val window = context.window

        // clear FLAG_TRANSLUCENT_STATUS flag:
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)

        // add FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS flag to the window
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)

        // finally change the color
        window.statusBarColor = ContextCompat.getColor(context, color)
    }

    fun isRequestError(context: Context, json: JSONObject): Boolean {
        return when (json.getInt("status")) {
            in 200..300 -> {
                false
            }

            401 -> {
                logoutAccount(context); true
            }

            else -> {
                val message = json.getString("message")
                context.showErrorAlert(message)
                true
            }
        }
    }

    fun logoutAccount(context: Context) {
        val savePref = SavePref(context)
        val deviceToken = savePref.deviceToken
        val email = savePref.email
        val password = savePref.password
        val rememberMe = savePref.rememberMe
        val tenant = savePref.tenant
        savePref.prefs.edit().clear().apply()
        // to can get old values in remember me case
        savePref.logOut = true
        savePref.deviceToken = deviceToken
        savePref.tenant = tenant
        savePref.email = email
        savePref.password = password
        savePref.rememberMe = rememberMe
        val intent = Intent(context, SignInActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }


    private fun requestUpdateLocalization(context: Context, language: String) {
        val formBuilder = FormBody.Builder()
        formBuilder.add("locale", language)
        val formBody = formBuilder.build()
        ApiUtils.getService(context).changeLocale(formBody)
            .enqueue(object : Callback<ResponseBody> {
                override fun onResponse(
                    call: Call<ResponseBody>,
                    response: Response<ResponseBody>
                ) {
                }

                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                }
            })
    }

    fun splitAddress(address: String): List<String> {
        val strArray = address.split(",")
        val chuckedArray = strArray.chunked(2)
        return chuckedArray.map { it.joinToString() }
    }

    @SuppressLint("MissingPermission")
    fun getLastKnownLocation(context: Context): Location {
        val locationManager = context.getSystemService(LOCATION_SERVICE) as LocationManager
        val providers = locationManager.getProviders(true)
        var bestLocation: Location? = null
        providers.forEach { provider ->
            locationManager.getLastKnownLocation(provider)?.let { location ->
                bestLocation = location
            }
        }
        return bestLocation!!
    }

    fun createNotificationChannel(context: Context) {
        val audioAttributes = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .build()
        val sound =
            Uri.parse(("android.resource://" + context.applicationContext.packageName) + "/" + R.raw.notification_sound)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                ARRIVAL_NOTIFICATION_ID,
                ARRIVAL_NOTIFICATION_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                lightColor = Color.GREEN
                enableVibration(true)
                enableLights(true)
                setSound(sound,audioAttributes)
            }
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
        showNotification(context.applicationContext)
    }

    @SuppressLint("MissingPermission", "RemoteViewLayout")
    private fun showNotification(context: Context) {
        val notificationLayout =
            RemoteViews(context.packageName, R.layout.layout_custom_notification)
        val customNotificationLayout = LayoutInflater.from(context)
            .inflate(R.layout.layout_custom_notification, null) as ViewGroup

        customNotificationLayout.setBackgroundResource(R.color.lightGray)


        val notification = NotificationCompat.Builder(context, ARRIVAL_NOTIFICATION_ID).apply {
            setAutoCancel(true)
            setSmallIcon(R.drawable.icon_notification)
            setPriority(NotificationCompat.PRIORITY_HIGH)
            setOngoing(true)
            setStyle(NotificationCompat.DecoratedCustomViewStyle())
            setCustomContentView(notificationLayout)
        }.build()
        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    fun generateIdempotencyKey(): String {
        val formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
        val datetime = LocalDateTime.now().format(formatter)
        val random = Random.nextInt(100000, 999999)
        return "$datetime-$random"
    }

}















