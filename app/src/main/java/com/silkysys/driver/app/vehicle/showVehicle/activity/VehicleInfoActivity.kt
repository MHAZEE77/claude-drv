package com.silkysys.driver.app.vehicle.showVehicle.activity

import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.google.android.material.tabs.TabLayoutMediator
import com.silkysys.driver.R
import com.silkysys.driver.app.utility.BaseActivityWithSideMenu
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.utility.SavePref
import com.silkysys.driver.app.vehicle.showVehicle.VehicleDetailsViewModel
import com.silkysys.driver.app.vehicle.showVehicle.VehicleStatus
import com.silkysys.driver.app.vehicle.showVehicle.adapter.VehicleDetailsPagerAdapter
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.databinding.ActivityVehicleInfoBinding
import com.silkysys.driver.temp.extension.showErrorAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@AndroidEntryPoint
class VehicleInfoActivity : BaseActivityWithSideMenu() {
    @Inject
    lateinit var savePref: SavePref
    private lateinit var binding: ActivityVehicleInfoBinding
    private lateinit var progressDialog: ProgressDialog
    private val vehicleDetailsViewModel: VehicleDetailsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityVehicleInfoBinding.inflate(layoutInflater)
        progressDialog= Constants.getProgressDialog(this)
        setContentView(binding.root)
        observeGetVehicle()
    }

    private fun observeGetVehicle() {
        vehicleDetailsViewModel.vehicleStatus.flowWithLifecycle(
            lifecycle,Lifecycle.State.STARTED).onEach {
                result -> handleResult(result)}
            .launchIn(lifecycleScope)
    }

    private fun handleResult(result: VehicleStatus) {
        when(result){
            is VehicleStatus.Init -> Unit
            is VehicleStatus.SuccessVehicle -> handleSuccess(result)
            is VehicleStatus.ErrorVehicle -> showErrorAlert(result.vehicleResponse.message)
            is VehicleStatus.ShowVehicleError -> {
                showErrorAlert(getString(R.string.api_request_error))
                Log.i("error in get details",result.message)
            }
            is VehicleStatus.SetLoading -> handleLoading(result.loading)
        }
    }

    private fun handleSuccess(result: VehicleStatus.SuccessVehicle) {
        val vehicleDetailsPagerAdapter= VehicleDetailsPagerAdapter(supportFragmentManager,lifecycle)
        binding.vehicleViewpager.adapter= vehicleDetailsPagerAdapter
        if (savePref.language== "ar")
            binding.vehicleViewpager.layoutDirection= View.LAYOUT_DIRECTION_RTL
        else
            binding.vehicleViewpager.layoutDirection= View.LAYOUT_DIRECTION_LTR
        val statusArray = arrayOf(getString(R.string.odometer),getString(R.string.fuel))
        TabLayoutMediator(binding.vehicleTabs, binding.vehicleViewpager){
            tab,position -> tab.text = statusArray[position]}.attach()
        // assign all values for the vehicle
        binding.tvName.text= result.showVehicleEntity.vehicleDetails.maker.plus(
                result.showVehicleEntity.vehicleDetails.year)
        binding.tvPlate.text= result.showVehicleEntity.vehicleDetails.licencePlate
        binding.tvStartDate.text= result.showVehicleEntity.vehicleDetails.startDate
        binding.tvEndDate.text= result.showVehicleEntity.vehicleDetails.endDate

        binding.tvLatestOdo.text= result.showVehicleEntity.latestMeter?.meterRecorded ?: "0"
            .plus(result.showVehicleEntity.latestMeter?.primaryMeter)

        binding.tvLatestFuel.text= result.showVehicleEntity.latestFuel?.addedFuel ?: "0"
            .plus(result.showVehicleEntity.latestFuel?.fuelUnit)

        binding.tvOdometerCreator.text= result.showVehicleEntity.latestMeter?.createdBy ?: ""
        binding.tvFuelCreator.text= result.showVehicleEntity.latestFuel?.createdBy ?: ""
        // end of vehicle info
    }

    private fun handleLoading(loading: Boolean) {
        if (loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }

    override fun onResume() {
        super.onResume()
        vehicleDetailsViewModel.getVehicleDetails()
        Constants.unCheckedMenuItems(navigationView)
        navigationView.menu.getItem(1).subMenu?.getItem(1)?.isChecked = true
    }
    override fun setToolBarSetting() {
        baseTitle.text=getString(R.string.nav_vehicle)
    }
}