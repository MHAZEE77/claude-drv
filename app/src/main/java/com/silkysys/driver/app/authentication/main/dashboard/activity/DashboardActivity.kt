package com.silkysys.driver.app.authentication.main.dashboard.activity

import android.Manifest
import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.ProgressDialog
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.CompoundButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.Priority
import com.google.android.gms.location.SettingsClient
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.main.dashboard.AvailabilityStatus
import com.silkysys.driver.app.authentication.main.dashboard.DashStatus
import com.silkysys.driver.app.authentication.main.dashboard.DashboardViewModel
import com.silkysys.driver.app.authentication.main.dashboard.adapter.TodayTasksAdapter
import com.silkysys.driver.app.authentication.main.tasks.activity.MainActivity
import com.silkysys.driver.app.authentication.profile.activity.ProfileActivity
import com.silkysys.driver.app.authentication.signIn.activity.SignInActivity
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.activity.DeliverySheetActivity
import com.silkysys.driver.app.driverLocationService.DriverLocationService
import com.silkysys.driver.app.reportIssue.reportsHistory.activity.ReportsActivity
import com.silkysys.driver.temp.services.BackgroundLocationService
import com.silkysys.driver.app.tasks.collectMoney.activity.CompleteTaskActivity
import com.silkysys.driver.app.tasks.map.activity.MapActivity
import com.silkysys.driver.app.tasks.scanPackages.activity.ScanPackagesActivity
import com.silkysys.driver.app.transactions.showTransactions.activity.TransactionsActivity
import com.silkysys.driver.app.utility.BaseActivityWithSideMenu
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.utility.SavePref
import com.silkysys.driver.app.utility.Utility
import com.silkysys.driver.app.vehicle.showVehicle.activity.VehicleInfoActivity
import com.silkysys.driver.databinding.ActivityDashboardBinding
import com.silkysys.driver.domain.authentication.dashboard.entity.DashboardEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.model.network.ApiUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@AndroidEntryPoint
class DashboardActivity : BaseActivityWithSideMenu(),
    TodayTasksAdapter.TaskClickListener, CompoundButton.OnCheckedChangeListener {
    private val dashboardViewModel: DashboardViewModel by viewModels()
    private lateinit var progressDialog: ProgressDialog
    private lateinit var binding: ActivityDashboardBinding
    private var permissionGranted: Boolean = false
    private var isExpanded = false
    private var callSwitchListener = false
    @Inject
    lateinit var savePref: SavePref
    private var latitude: String = "0"
    private var longitude: String = "0"
    private lateinit var currentLocation: Location
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    private val PERMISSIONS_REQUEST_CODE = 1001
    private val REQUEST_CHECK_SETTINGS = 1002
    private val REQUIRED_PERMISSIONS = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    private lateinit var locationRequest: LocationRequest
    private lateinit var settingsClient: SettingsClient
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        progressDialog = Constants.getProgressDialog(this)
        binding.swStatusSwitch.setOnCheckedChangeListener(this)
        settingsClient = LocationServices.getSettingsClient(this)
        createLocationRequest()
        checkPermissionsAndSettings()
        observeShowDashboard()
        observeAvailability()
        setOnClicks()
    }
    private fun observeAvailability() {
        dashboardViewModel.availabilityStatus
            .flowWithLifecycle(lifecycle,Lifecycle.State.STARTED).onEach {result->
                handelAvailability(result)
            }.launchIn(lifecycleScope)
    }

    private fun handelAvailability(result: AvailabilityStatus) {
        when(result){
            is AvailabilityStatus.Init -> Unit
            is AvailabilityStatus.SetAvailableDriverLoading -> handleLoading(result.loading)
            is AvailabilityStatus.ErrorAvailableDriver -> {
                showErrorAlert(result.driverAvailabilityResponse.message) }
            is AvailabilityStatus.ShowAvailableDriver -> {
                Log.i("error in availability ", result.message)
                showErrorAlert(getString(R.string.api_request_error))}
            is AvailabilityStatus.SuccessAvailableDriver -> {
//                binding.swStatusSwitch.isChecked =
//                    result.driverAvailabilityEntity.isAvailable==1
            }
        }
    }

    @SuppressLint("MissingPermission")
     private fun getCurrentLocation(){
        fusedLocationProviderClient =  LocationServices.getFusedLocationProviderClient(this)
        val location = fusedLocationProviderClient.lastLocation
        location.addOnSuccessListener {
            if (it != null) {
                currentLocation = it
                latitude= currentLocation.latitude.toString()
                longitude= currentLocation.longitude.toString()
            }
            Log.i("Location Lat : ",latitude)
            Log.i("Location Long : ",longitude)
        }

    }
    private fun setOnClicks() {
        binding.srDashboard.setOnRefreshListener {
            onRefresh()
        }
        binding.relTotalTasks.setOnClickListener {
            val i = Intent(this, MainActivity::class.java)
            startActivity(i)
        }
        binding.relTrips.setOnClickListener {
            val i = Intent(this, MainActivity::class.java)
            i.putExtra("completed",true)
            startActivity(i)
        }
        binding.relIssues.setOnClickListener {
            val i = Intent(this, ReportsActivity::class.java)
            startActivity(i)
        }
        binding.relCash.setOnClickListener {
            val i = Intent(this, TransactionsActivity::class.java)
            startActivity(i)
        }
        binding.ivShowAllTasks.setOnClickListener {
            val i = Intent(this, MapActivity::class.java)
            startActivity(i)
        }
        binding.tvSeeAll.setOnClickListener {
            val i = Intent(this, MainActivity::class.java)
            startActivity(i)
        }
        binding.ivUserImage.setOnClickListener {
            val i = Intent(this, ProfileActivity::class.java)
            startActivity(i)
        }
        binding.fabReportIssue.setOnClickListener {
            shrinkFab()
            val i = Intent(this, ReportsActivity::class.java)
            i.putExtra("quickAdd", true)
            startActivity(i)
        }
        binding.fabOdometer.setOnClickListener {
            shrinkFab()
            val i = Intent(this, VehicleInfoActivity::class.java)
            startActivity(i)
        }
        binding.mainFabBtn.setOnClickListener {
            if (isExpanded) {
                shrinkFab()
            } else {
                expandFab()
            }
        }
    }

    private fun observeShowDashboard() {
        dashboardViewModel.dashStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result ->
                handleResult(result)
            }.launchIn(lifecycleScope)
    }

    private fun handleResult(result: DashStatus) {
        when (result) {
            is DashStatus.Init -> Unit
            is DashStatus.SuccessShow -> handelSuccessShow(result.dashboardEntity)
            is DashStatus.ErrorShow -> invalidToken(result.dashboardResponse.message)
            is DashStatus.SetLoading -> handleLoading(result.loading)
            is DashStatus.ShowCrash -> invalidToken(result.message)
        }
    }
    private fun isServiceRunning(serviceClass: Class<*>): Boolean {
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                return true
            }
        }
        return false
    }
    @SuppressLint("UseCompatLoadingForDrawables", "SetTextI18n")
    private fun handelSuccessShow(dashboardEntity: DashboardEntity) {
        if (permissionGranted && dashboardEntity.info.driver.isAvailable == 1) {
            binding.swStatusSwitch.isChecked = true
            if (!isServiceRunning(DriverLocationService::class.java)) {
                val intent = Intent(this, DriverLocationService::class.java)
                intent.putExtra("driverId", 5)
                startForegroundService(intent)
            }
        }
        callSwitchListener= true
        binding.tvUserName.text = dashboardEntity.info.driver.name
        binding.tvTotalOrders.text = dashboardEntity.statistics.total_orders.toString()
        binding.tvTotalIssues.text = dashboardEntity.statistics.total_issues.toString()
        binding.tvTotalTrips.text = dashboardEntity.statistics.total_trips.toString()
        binding.tvCOH.text = dashboardEntity.statistics.coh.toString()
        binding.tvTodayCount.text = dashboardEntity.todayTasks.size.toString()
        if (dashboardEntity.info.driver.image != null) {
            Glide.with(this)
                .load(dashboardEntity.info.driver.image)
                .fitCenter()
                .placeholder(getDrawable(R.drawable.image_placeholder))
                .into(binding.ivUserImage)
        }
        dashboardEntity.info.vehicle?.let {
            savePref.hasVehicle = true
            binding.tvVehicleDetails.text =
                dashboardEntity.info.vehicle.name + getString(R.string.odometer_label) +
                        dashboardEntity.info.vehicle.pedometer
        } ?: run {
            savePref.hasVehicle = false
            binding.mainFabBtn.visibility = View.GONE
            binding.tvVehicleDetails.text = getString(R.string.no_vehicle_assigned)
        }
        if (dashboardEntity.todayTasks.isNotEmpty()) {
            binding.rvTasks.visibility = View.VISIBLE
            binding.tvSeeAll.visibility = View.VISIBLE
            binding.tvTodayCount.visibility = View.VISIBLE
            binding.tvNoTasks.visibility = View.GONE
            binding.ivEmptyImage.visibility = View.GONE
            val adapter = TodayTasksAdapter(dashboardEntity.todayTasks, this)
            binding.rvTasks.adapter = adapter
            binding.rvTasks.layoutManager = LinearLayoutManager(this)
        } else {
            binding.rvTasks.visibility = View.GONE
            binding.tvSeeAll.visibility = View.GONE
            binding.tvTodayCount.visibility = View.GONE
            binding.tvNoTasks.visibility = View.VISIBLE
            binding.ivEmptyImage.visibility = View.VISIBLE
        }
    }

    override fun onTaskClick(task: DashboardEntity.Tasks) {
        val intent = Intent(this, ScanPackagesActivity::class.java)
        intent.putExtra("taskId", task.id)
        startActivity(intent)
    }

    private fun shrinkFab() {
        binding.ivShowAllTasks.visibility = View.VISIBLE
        binding.fabOdometer.visibility = View.GONE
        binding.fabReportIssue.visibility = View.GONE
        binding.tvOdometer.visibility = View.GONE
        binding.tvReportIssue.visibility = View.GONE
        binding.mainFabBtn.startAnimation(rotateAntiClockWiseFabAnim)
        binding.fabOdometer.startAnimation(toBottomFabAnim)
        binding.fabReportIssue.startAnimation(toBottomFabAnim)
        binding.tvOdometer.startAnimation(toBottomFabAnim)
        binding.tvReportIssue.startAnimation(toBottomFabAnim)
        isExpanded = !isExpanded
    }

    private fun expandFab() {
        binding.ivShowAllTasks.visibility = View.GONE
        binding.fabOdometer.visibility = View.VISIBLE
        binding.fabReportIssue.visibility = View.VISIBLE
        binding.tvOdometer.visibility = View.VISIBLE
        binding.tvReportIssue.visibility = View.VISIBLE
        binding.mainFabBtn.startAnimation(rotateClockWiseFabAnim)
        binding.fabOdometer.startAnimation(fromBottomFabAnim)
        binding.fabReportIssue.startAnimation(fromBottomFabAnim)
        binding.tvOdometer.startAnimation(fromBottomFabAnim)
        binding.tvReportIssue.startAnimation(fromBottomFabAnim)
        isExpanded = !isExpanded
    }

    private val fromBottomFabAnim: Animation by lazy {
        AnimationUtils.loadAnimation(this, R.anim.from_bottom_fab)
    }
    private val toBottomFabAnim: Animation by lazy {
        AnimationUtils.loadAnimation(this, R.anim.to_bottom_fab)
    }
    private val rotateClockWiseFabAnim: Animation by lazy {
        AnimationUtils.loadAnimation(this, R.anim.rotate_clock_wise)
    }
    private val rotateAntiClockWiseFabAnim: Animation by lazy {
        AnimationUtils.loadAnimation(this, R.anim.rotate_anti_clock_wise)
    }

    private fun handleLoading(loading: Boolean) {
        if (loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }

    override fun setToolBarSetting() {
        baseTitle.text = getString(R.string.dashboard)
    }

    override fun onResume() {
        super.onResume()
        binding.srDashboard.isRefreshing = true
        onRefresh()
        Constants.unCheckedMenuItems(navigationView)
        navigationView.menu.getItem(0).subMenu?.getItem(0)?.isChecked = true
        navigationView.menu.getItem(1).subMenu?.getItem(1)?.isChecked = false

    }
    private fun invalidToken(message: String?){
        showErrorAlert(getString(R.string.session_expired)) {
            Log.i("error in show", message!!)
            savePref.authorization = ""
            savePref.tenant = ""
            val i = Intent(this, SignInActivity::class.java)
            startActivity(i)
        }
    }
    private fun onRefresh() {
        if (binding.srDashboard.isRefreshing) {
            dashboardViewModel.showDashboard()
            binding.srDashboard.isRefreshing = false
        }
    }
    override fun onCheckedChanged(
        buttonView: CompoundButton,
        isChecked: Boolean
    ){
        if (permissionGranted) {
            if (callSwitchListener) {
                dashboardViewModel.setDriverAvailability(
                    latitude.toDouble(), longitude.toDouble()
                )
            }
            if (isChecked) {
                if (!isServiceRunning(DriverLocationService::class.java)) {
                    val intent = Intent(this, DriverLocationService::class.java)
                    intent.putExtra("driverId", 10)
                    startForegroundService(intent)
                }
            } else {
                stopService(Intent(this, DriverLocationService::class.java))
            }
        }
        else{
            checkPermissionsAndSettings()
        }
    }
    private fun checkPermissionsAndSettings() {
        if (!hasLocationPermissions()) {
            requestLocationPermissions()
        } else {
            checkLocationSettings()
        }
    }
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSIONS_REQUEST_CODE && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            checkLocationSettings()
        } else {
            Toast.makeText(this, "Location permissions are required.", Toast.LENGTH_SHORT).show()
        }
    }
    private fun hasLocationPermissions(): Boolean {
        return REQUIRED_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }
    private fun requestLocationPermissions() {
        ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, PERMISSIONS_REQUEST_CODE)
    }
    private fun createLocationRequest() {
        locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000)
            .setMinUpdateIntervalMillis(5000)
            .build()
    }

    private fun checkLocationSettings() {
        val builder = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)
            .setAlwaysShow(true) // Show dialog even if already enabled
        settingsClient.checkLocationSettings(builder.build())
            .addOnSuccessListener {
                // All settings are satisfied
                permissionGranted= true
                getCurrentLocation()
            }
            .addOnFailureListener { exception ->
                permissionGranted= false
                if (exception is ResolvableApiException) {
                    try {
                        exception.startResolutionForResult(this, REQUEST_CHECK_SETTINGS)
                    } catch (sendEx: IntentSender.SendIntentException) {
                        // Handle exception
                    }
                }
            }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CHECK_SETTINGS) {
            if (resultCode == RESULT_OK) {
                permissionGranted = true
                getCurrentLocation()
                Toast.makeText(this, "GPS enabled.", Toast.LENGTH_SHORT).show()
            } else {
                permissionGranted = false
                Toast.makeText(this, "GPS is required.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}