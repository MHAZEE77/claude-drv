package com.silkysys.driver.app.utility

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.main.dashboard.activity.DashboardActivity
import com.silkysys.driver.app.authentication.main.tasks.activity.MainActivity
import com.silkysys.driver.app.authentication.profile.activity.ProfileActivity
import com.silkysys.driver.app.authentication.signIn.LogoutStatus
import com.silkysys.driver.app.authentication.signIn.SignInViewModel
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.activity.DeliverySheetActivity
import com.silkysys.driver.app.performance.driverPerformance.activity.PerformanceActivity
import com.silkysys.driver.app.reportIssue.reportsHistory.activity.ReportsActivity
import com.silkysys.driver.app.transactions.showTransactions.activity.TransactionsActivity
import com.silkysys.driver.app.vehicle.showVehicle.activity.VehicleInfoActivity
import com.silkysys.driver.databinding.ActivityBaseWithSideMenuBinding
import dagger.hilt.android.AndroidEntryPoint


import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope

@AndroidEntryPoint
abstract class BaseActivityWithSideMenu : BaseActivity(),
    NavigationView.OnNavigationItemSelectedListener {
    private lateinit var binding: ActivityBaseWithSideMenuBinding
     private lateinit var drawerLayout: DrawerLayout
    lateinit var toolbar: Toolbar
    lateinit var editProfile: TextView
    lateinit var baseTitle: TextView
    lateinit var navigationView: NavigationView

    private val signInViewModel: SignInViewModel by viewModels()
    private val progress: ProgressDialog by lazy { Constants.getProgressDialog(this) }

    @SuppressLint("InflateParams", "UseCompatLoadingForDrawables")
    override fun setContentView(view: View?) {
        drawerLayout= layoutInflater.inflate(R.layout.activity_base_with_side_menu,null) as DrawerLayout
        super.setContentView(drawerLayout)
        binding= ActivityBaseWithSideMenuBinding.inflate(layoutInflater)
        val frameLayout= drawerLayout.findViewById<FrameLayout>(R.id.activityContainer)
        frameLayout.addView(view)
        toolbar= drawerLayout.findViewById(R.id.base_toolbar)
        toolbar.title=""
        editProfile= drawerLayout.findViewById(R.id.tv_editProfile)
        baseTitle= drawerLayout.findViewById(R.id.baseTitle)
        // should call it before draw action bar
        setToolBarSetting()
        setSupportActionBar(toolbar)
        navigationView= drawerLayout.findViewById(R.id.navigationView)
        navigationView.setNavigationItemSelectedListener(this)
        val toggle= ActionBarDrawerToggle(this,drawerLayout,toolbar,R.string.menu_open,R.string.menu_close)
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
        val actionbar = supportActionBar
        actionbar?.setDisplayHomeAsUpEnabled(true)
        actionbar?.setHomeAsUpIndicator(R.drawable.side_menu_ic)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLogout()
    }

    abstract fun setToolBarSetting()
    private fun uncheckAllMenuItems(menu: Menu) {
        for (i in 0 until menu.size()) {
            val menuItem = menu.getItem(i)
            menuItem.isChecked = false // Uncheck the main menu item
            if (menuItem.hasSubMenu()) {
                val subMenu = menuItem.subMenu
                if (subMenu != null) {
                    for (j in 0 until subMenu.size()) {
                        subMenu.getItem(j)?.isChecked = false
                    }
                }
            }
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        drawerLayout.closeDrawer(navigationView)
        if (item.isChecked) {
            drawerLayout.closeDrawer(navigationView)
            return false
        } else {
//            uncheckAllMenuItems(navigationView.menu)
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    openDashboard()
                    return true
                }
                R.id.nav_tasks -> {
                    openMain()
                    return true
                }
                R.id.nav_performance -> {
                    openPerformance()
                    return true
                }
                R.id.nav_transactions -> {
                    openTransactionsActivity()
                    return true
                }
                R.id.nav_vehicle -> {
                    openVehicleInfoActivity()
                    return true
                }
                R.id.nav_report_issue -> {
                    openReportIssueActivity()
                    return true
                }
//                R.id.nav_drs -> {
//                    openDRSActivity()
//                    return true
//                }
                R.id.nav_profile -> {
                    openProfile()
                    return true
                }
                R.id.nav_change_language -> {
                    changeLanguageDialog()
                    return true
                }
                 R.id.nav_log_out -> {
                     logOut()
                     return true
                 }
            }
        }
        return true
    }
    private fun changeLanguageDialog(){
        Utility.changeLanguageDialog(this)
    }
    private fun openDashboard() {
        val intent = Intent(this, DashboardActivity::class.java)
        startActivity(intent)
     }
    private fun openMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
     }
    private fun openPerformance() {
         val intent = Intent(this, PerformanceActivity::class.java)
        startActivity(intent)
      }
    private fun openProfile() {
        val intent = Intent(this, ProfileActivity::class.java)
        startActivity(intent)
     }

    private fun openVehicleInfoActivity() {
        val intent = Intent(this, VehicleInfoActivity::class.java)
        startActivity(intent)
     }

    private fun openReportIssueActivity() {
        val intent = Intent(this, ReportsActivity::class.java)
        startActivity(intent)
      }
    private fun openTransactionsActivity() {
        val intent = Intent(this, TransactionsActivity::class.java)
        startActivity(intent)
    }
    private fun openDRSActivity() {
        val intent = Intent(this, DeliverySheetActivity::class.java)
        startActivity(intent)
      }
//    private fun logOut(){
//        1
//        AlertDialog.Builder(this)
//            .setTitle(getString(R.string.log_out).capitalize())
//            .setMessage(getString(R.string.alarm_log_out))
//            .setCancelable(false)
//            .setPositiveButton(getString(android.R.string.yes)) { dialog, which ->
//                requestsLogoutAPi()
//            }
//            .setNegativeButton(getString(android.R.string.no), null)
//            .show()
//
//        }
//        private fun requestsLogoutAPi(){
//            ApiUtils.getService(this).logout().enqueue(object : Callback<ResponseBody> {
//                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {}
//                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {}
//            })
//            Utility.logoutAccount(this@BaseActivityWithSideMenu)
//        }


    private fun logOut() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.log_out).replaceFirstChar { it.uppercase() })
            .setMessage(getString(R.string.alarm_log_out))
            .setCancelable(false)
            .setPositiveButton(getString(android.R.string.yes)) { _, _ ->
                signInViewModel.logout()
            }
            .setNegativeButton(getString(android.R.string.no), null)
            .show()
    }

    private fun observeLogout() {
        signInViewModel.logoutStatus
            .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { handleLogout(it) }
            .launchIn(lifecycleScope)
    }

    private fun handleLogout(result: LogoutStatus) {
        when (result) {
            is LogoutStatus.Init -> Unit
            is LogoutStatus.SetLoading -> setLogoutLoading(result.loading)
            is LogoutStatus.SuccessLogout -> finishLogout()
            is LogoutStatus.ErrorLogout -> finishLogout()   // e.g. 401 on an expired token
            is LogoutStatus.ShowError -> {
                Log.i("ShowError in logout", result.message)
                finishLogout()                               // e.g. offline: still log out locally
            }
        }
    }

    private fun setLogoutLoading(loading: Boolean) {
        if (loading) progress.show() else progress.dismiss()
    }

    private fun finishLogout() {
        signInViewModel.resetLogoutStatus()
        Utility.logoutAccount(this)
    }

    override fun onDestroy() {
        if (progress.isShowing) progress.dismiss()
        super.onDestroy()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
         when (item.itemId) {
            android.R.id.home -> {
                drawerLayout.openDrawer(GravityCompat.START)
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }
}