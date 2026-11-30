package com.silkysys.driver.app.authentication.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import com.google.android.gms.tasks.*
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.AppUpdateType.IMMEDIATE
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.firebase.messaging.FirebaseMessaging
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.main.dashboard.activity.DashboardActivity
import com.silkysys.driver.app.authentication.main.tasks.activity.MainActivity
import com.silkysys.driver.app.utility.BaseActivity
import com.silkysys.driver.app.authentication.signIn.activity.SignInActivity
import com.silkysys.driver.app.utility.SavePref

class LauncherActivity : BaseActivity() {

    private lateinit var savePref: SavePref
    private lateinit var appUpdateManager: AppUpdateManager
    private val UPDATE_REQUEST_CODE= 1
     override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_launcher)
        appUpdateManager = AppUpdateManagerFactory.create(this)
        savePref = SavePref(this)
        FirebaseMessaging.getInstance().token.addOnSuccessListener { newToken ->
            savePref.deviceToken = newToken
            Log.e("newToken", newToken)
        }
        Handler().postDelayed({
            startLoginActivity()
        }, 3000)

    }

    // Methods
    private fun startLoginActivity() {
        // check if update available
        checkUpdate()
    }

    private fun checkUpdate() {
        // Returns an intent object that you use to check for an update.
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo
        // Checks that the platform will allow the specified type of update.
        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability()
                == UpdateAvailability.UPDATE_AVAILABLE
            ) {
                // Request the update.
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    IMMEDIATE,
                    this, UPDATE_REQUEST_CODE
                )
            } else {
                if (savePref.logOut){
                    val intent = Intent(this, SignInActivity::class.java)
                    startActivity(intent)
                    finish()
                }else{
                    val intent = Intent(this, DashboardActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }
        }.addOnFailureListener {
            if (savePref.logOut){
                val intent = Intent(this, SignInActivity::class.java)
                startActivity(intent)
                finish()
            }else{
                val intent = Intent(this, DashboardActivity::class.java)
                startActivity(intent)
                finish()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability()
                == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
            ) {
                // If an in-app update is already running, resume the update.
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    IMMEDIATE,
                    this, UPDATE_REQUEST_CODE
                )
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == UPDATE_REQUEST_CODE && resultCode != RESULT_OK) {
            checkUpdate()
        } else {
            if (savePref.logOut){
                val intent = Intent(this, SignInActivity::class.java)
                startActivity(intent)
                finish()
            }else{
                val intent = Intent(this, DashboardActivity::class.java)
                startActivity(intent)
                finish()
            }
        }
    }
}
