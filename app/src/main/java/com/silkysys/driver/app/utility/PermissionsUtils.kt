package com.silkysys.driver.app.utility

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class PermissionsUtils(val activity: Activity) {
    val requestCallPhonePermission = arrayOf(Manifest.permission.CALL_PHONE)
    val requestCameraPermission = arrayOf(Manifest.permission.CAMERA)
    val requestChangeWifiState =
        arrayOf(
            Manifest.permission.CHANGE_WIFI_STATE,
            Manifest.permission.ACCESS_WIFI_STATE
        )

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    val requestStoragePermissionAndroid13 = arrayOf(
        Manifest.permission.CAMERA
        )
    val requestStoragePermission = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.READ_EXTERNAL_STORAGE,
        Manifest.permission.WRITE_EXTERNAL_STORAGE
    )
    val requestPickPermission = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.READ_EXTERNAL_STORAGE,
        Manifest.permission.WRITE_EXTERNAL_STORAGE
    )
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    val requestPickPermissionAndroid13 = arrayOf(
        Manifest.permission.CAMERA
    )
    val requestRecordAudioPermission = arrayOf(Manifest.permission.RECORD_AUDIO)
    val requestFineLocationPermission = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    val requestGroupPermission1 = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.READ_EXTERNAL_STORAGE,
        Manifest.permission.WRITE_EXTERNAL_STORAGE,
        Manifest.permission.RECORD_AUDIO
    )

    fun requestPermission(permissions: Array<String>, code: Int) {
        ActivityCompat.requestPermissions(activity, permissions, code)
    }

    fun isGrantedPermission(permissionsList: Array<String>): Boolean {
        for (permission in permissionsList) {
            if (ContextCompat.checkSelfPermission(
                    activity,
                    permission
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return false
            }
        }
        return true
    }

    companion object {
        const val REQUEST_PERMISSIONS_CODE_CAMERA = 1201
        const val REQUEST_PERMISSIONS_CODE_STORAGE = 1202
        const val REQUEST_PERMISSIONS_CODE_GROUP = 1203
        const val REQUEST_PERMISSIONS_CODE_RECORD_AUDIO = 1204
        const val REQUEST_PERMISSIONS_CODE_FINE_LOCATION = 1205
        const val REQUEST_PERMISSIONS_CODE_CALL_PHONE = 1206
        const val REQUEST_PERMISSIONS_WIFI_STATE = 1207
    }
}