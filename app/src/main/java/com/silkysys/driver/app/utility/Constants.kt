package com.silkysys.driver.app.utility

import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.app.ProgressDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.BounceInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.forEach
import com.bumptech.glide.Glide
import com.google.android.material.navigation.NavigationView
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.silkysys.driver.R
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*


/**
 *
 * Created by: Mahmoud Ibrahim on 5/25/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

object Constants {

    const val ORDER_ID_KEY = "orderId"
    const val ARRIVAL_NOTIFICATION_ID = "Arrival-Task-ID"
    const val ARRIVAL_NOTIFICATION_NAME = "Arrival-Task-Name"
    const val NOTIFICATION_ID = 12
    const val ARRIVAL_DISTANCE = 200
    const val STATUS_PARTIAL_DELIVERED = "partial-delivered"
    const val STATUS_NOT_DELIVERED = "not-delivered"
    const val OTP_LENGTH= 4
    const val SCHEDULED ="scheduled"
    const val LOADED="loaded"
    const val ASSIGNED="assigned"
    const val ARRIVED="arrived"
    const val PARTIAL_LOADED="partial_loaded"
    const val IN_TRANSIT="in_transit"
    const val COMPLETED="completed"
    const val DELIVERED="c_delivered"
    const val NOT_DELIVERED="c_not_delivered"
    const val CANCELLED="canceled"

     fun valueIsDouble(inputText: String): Boolean {
        val regex = "^(?!\\.0+$)(?!0+$)(\\d+|\\d*\\.\\d+)$"
        return inputText.matches(Regex(regex))
    }
    fun showAlertDialog(context: Context, status: String, onButtonContinueClick: () -> Unit) {
        var alertDialog: AlertDialog? = null
        val builder = AlertDialog.Builder(context)
        val inflater = LayoutInflater.from(context)
        val dialogView = inflater.inflate(R.layout.order_delivery_layout, null)

        val orderStatus = dialogView.findViewById<TextView>(R.id.orderStatus)
        orderStatus.text = status

        val buttonContinue = dialogView.findViewById<Button>(R.id.buttonContinue)

        buttonContinue.setOnClickListener {
            onButtonContinueClick.invoke()
            alertDialog?.dismiss()
        }
        builder.setView(dialogView)
        alertDialog = builder.create()
        alertDialog.show()
    }


    fun getProgressDialog(activity: Activity): ProgressDialog {
        val mDialog = ProgressDialog(activity)
        mDialog.show()
        mDialog.setContentView(R.layout.loading_layout)
        mDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
//      mDialog.setCancelable(false)
        mDialog.dismiss()
        return mDialog
    }

    fun getOptimizationLoading(activity: Activity): ProgressDialog {
        val mDialog = ProgressDialog(activity)
        mDialog.setCancelable(false)
        mDialog.show()
        mDialog.setContentView(R.layout.optimization_loading)
        mDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val gifImageView = mDialog.findViewById<ImageView>(R.id.imgMagicLoading)
        Glide.with(activity)
            .asGif()
            .load(R.drawable.magic) // Replace with your GIF resource
            .into(gifImageView)

        // Adjust dialog size if needed
        val window = mDialog.window
        window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

//      mDialog.setCancelable(false)
        mDialog.dismiss()
        return mDialog
    }

    fun getRouteProgressDialog(activity: Activity): ProgressDialog {
        val mDialog = ProgressDialog(activity)
        mDialog.show()
        mDialog.setContentView(R.layout.route_loading_layout)
        mDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
//      mDialog.setCancelable(false)
        mDialog.dismiss()
        return mDialog
    }

    fun setProgressAnimate(pb: LinearProgressIndicator, progressTo: Int) {
        val animation = ObjectAnimator.ofInt(pb, "progress", 0, progressTo)
        animation.duration = 2000
        animation.interpolator = DecelerateInterpolator()
        animation.start()
    }

    @Throws(ParseException::class)
    fun dateTimeConverter(date: String?): String? {
        var currentDateTime = date
        currentDateTime = try {
            @SuppressLint("SimpleDateFormat")
            val originalFormat =
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
            originalFormat.timeZone = TimeZone.getTimeZone("UTC")
            val value = currentDateTime?.let { originalFormat.parse(it) }

            @SuppressLint("SimpleDateFormat")
            val targetFormat =
                SimpleDateFormat("yyyy-MM-dd hh:mm a")
            targetFormat.timeZone = TimeZone.getDefault()
            value?.let { targetFormat.format(it) }
        } catch (e: Exception) {
            "00-00-0000 00:00"
        }
        return currentDateTime
    }

    fun unCheckedMenuItems(navigationView: NavigationView) {
        navigationView.menu.forEach { item ->
            item.subMenu?.forEach {
                it.isChecked=false
            }
        }
    }
}