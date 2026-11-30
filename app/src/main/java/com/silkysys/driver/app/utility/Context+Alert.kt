package com.silkysys.driver.temp.extension

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.location.Location
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.maps.model.LatLng
import com.silkysys.driver.R
import java.text.SimpleDateFormat
import java.util.*



fun Context.showErrorAlert(
    message: String,
    buttonName: String = getString(android.R.string.ok).capitalize(),
    callback: (() -> Unit)? = null
) {

    val dialogView: View = LayoutInflater.from(this).inflate(com.silkysys.driver.R.layout.alert_fali_layout, null)
    val builder = AlertDialog.Builder(this)
    builder.setView(dialogView)

    val dialog = builder.create()
    val title: TextView = dialogView.findViewById(R.id.textView)
    val positiveButton: Button = dialogView.findViewById(R.id.btOkPop)
    title.text = message
    positiveButton.text = buttonName
    dialog.show()

    positiveButton.setOnClickListener { v: View? ->
        callback?.invoke()
        dialog.dismiss()
    }
}

fun Context.showSuccessAlert(message: String, callback: (() -> Unit)? = null) {
    val view = LayoutInflater.from(this)
        .inflate(R.layout.alert_success_layout, LinearLayout(this))
    val textView = view.findViewById<TextView>(com.silkysys.driver.R.id.textView)
    textView.text = message

    AlertDialog.Builder(view.context)
        .setTitle(message)
        .setView(view)
        .setPositiveButton(getString(android.R.string.ok))
        { dialog, which ->
            callback?.invoke()
        }
        .show()

}

fun Context.vibratePhone() {
    val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    if (Build.VERSION.SDK_INT >= 26) {
        vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
        vibrator.vibrate(200)
    }
}

fun Context.playSoundOf(name: String) {
    val resID = resources.getIdentifier(name, "raw", packageName)
    val mediaPlayer = MediaPlayer.create(this, resID)
    mediaPlayer.start()
}

fun Location.toLatLng(): LatLng {
    return LatLng(this.latitude, this.longitude)
}

fun <T> MutableLiveData<T>.notifyObserver() {
    this.value = this.value
}

@SuppressLint("SimpleDateFormat")
fun String.parseToDate(format: String = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'"): Date? {
    return try {
        val df = SimpleDateFormat(format)
        df.parse(this)
    } catch (e: Exception) {
        null
    }
}

@SuppressLint("SimpleDateFormat")
fun Date.formatToWeekDaysAndMonth(): String {
    val df = SimpleDateFormat("yyyy-MM-dd HH:mm aa")
    return df.format(this)
}

@SuppressLint("SimpleDateFormat")
fun Date.formatToYear(): String {
    val df = SimpleDateFormat("yyyy")
    return df.format(this)
}

@SuppressLint("SimpleDateFormat")
fun Date.formatForApi(): String {
    val df = SimpleDateFormat("yyyy-MM-dd hh:mm:ss")
    return df.format(this)
}

@SuppressLint("SimpleDateFormat")
fun Date.toFormat(format: String) : String {
    val df = SimpleDateFormat(format)
    return df.format(this)
}