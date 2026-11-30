package com.silkysys.driver.app.utility

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.silkysys.driver.temp.model.User

import kotlinx.serialization.json.Json
import java.util.*

class SavePref(context: Context) {

    private val PREFS_FILENAME = "com.silkysys.driver.prefs"
    private val languageKey = "language"
    private val authorizationKey = "authorization_key"
    private val tenantKey = "tenantKey"
    private val rememberMeKey = "rememberMeKey"
    private val logOutKey = "logOutKey"
    private val deviceTokenKey = "device_token"
    private val emailKey = "email"
    private val hasVehicleKey = "hasVehicleKey"
    private val passwordKey = "password"
    private val tripIdKey = "TRIP-ID-PREF"
    private val orderIdKey = "ORDER-ID-PREF"
    private val orderArrivedKey = "ORDER-ARRIVED"
    private val tripCompletedKey = "TRIP-COMPLETED"


    val prefs: SharedPreferences = context.getSharedPreferences(PREFS_FILENAME, 0)

    var tripIdPref: Int
        get() = prefs.getInt(tripIdKey, 0)
        set(value) = prefs.edit().putInt(tripIdKey, value).apply()

    var orderIdPref: Int
        get() = prefs.getInt(orderIdKey, 0)
        set(value) = prefs.edit().putInt(orderIdKey, value).apply()

    var hasOrderArrived: Boolean
        get() = prefs.getBoolean(orderArrivedKey, false)
        set(value) = prefs.edit().putBoolean(orderArrivedKey, value).apply()
    var tripCompleted: Boolean
            get() = prefs.getBoolean(tripCompletedKey, false)
            set(value) = prefs.edit().putBoolean(tripCompletedKey, value).apply()


    var hasVehicle: Boolean
        get() = prefs.getBoolean(hasVehicleKey, true)
        set(value) = prefs.edit().putBoolean(hasVehicleKey, value).apply()


    var language: String
        get() = prefs.getString(languageKey, Locale.getDefault().language)!!
        set(value) = prefs.edit().putString(languageKey, value).apply()

    var authorization: String
        get() = prefs.getString(authorizationKey, "")!!
        set(value) = prefs.edit().putString(authorizationKey, value).apply()

    var bearerAuthorization: String
        get() = "Bearer " + prefs.getString(authorizationKey, "")!!
        set(value) = prefs.edit().putString(authorizationKey, value).apply()

    var tenant: String
        get() = prefs.getString(tenantKey, "")!!
        set(value) = prefs.edit().putString(tenantKey, value).apply()

    var deviceToken: String
        get() = prefs.getString(deviceTokenKey, "")!!
        set(value) = prefs.edit().putString(deviceTokenKey, value).apply()
    var email: String
        get() = prefs.getString(emailKey, "")!!
        set(value) = prefs.edit().putString(emailKey, value).apply()
    var rememberMe: Boolean
        get() = prefs.getBoolean(rememberMeKey, false)
        set(value) = prefs.edit().putBoolean(rememberMeKey, value).apply()
    var logOut: Boolean
        get() = prefs.getBoolean(logOutKey, true)
        set(value) = prefs.edit().putBoolean(logOutKey, value).apply()
    var password: String
        get() = prefs.getString(passwordKey, "")!!
        set(value) = prefs.edit().putString(passwordKey, value).apply()
    var sheetCode: String
        get() = prefs.getString("sheetCode", "")!!
        set(value) = prefs.edit().putString("sheetCode", value).apply()

    var pieceCodes: MutableSet<String>
        get() = prefs.getStringSet("pieceCodes", null)!!
        set(value) = prefs.edit().putStringSet("pieceCodes", value).apply()

    //USER Data
    var user: User?
        get() {
            val json = prefs.getString("user_key", null)
            if (json.isNullOrEmpty()) {
                return null
            }
            return Json {
                ignoreUnknownKeys = true; isLenient = true
            }.decodeFromString(User.serializer(), json)
        }
        set(value) {
            val gson = Gson()
            val json = gson.toJson(value)
            prefs.edit().putString("user_key", json).apply()
        }
}