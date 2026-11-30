package com.silkysys.driver.app.vehicle.showVehicle.fragment

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.silkysys.driver.R
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.adapter.AssignedAdapter
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.adapter.ConfirmedAdapter
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.vehicle.showVehicle.VehicleDetailsViewModel
import com.silkysys.driver.app.vehicle.showVehicle.VehicleStatus
import com.silkysys.driver.app.vehicle.showVehicle.adapter.OdometerAdapter
import com.silkysys.driver.app.vehicle.submitOdometer.activity.SubmitOdometerActivity
import com.silkysys.driver.databinding.FragmentOdometerHistoryBinding
import com.silkysys.driver.temp.extension.showErrorAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class OdometerHistoryFragment : Fragment() {
    private var haveOdometer: Boolean=false
    private lateinit var binding: FragmentOdometerHistoryBinding
     private val vehicleDetailsViewModel: VehicleDetailsViewModel by activityViewModels()
    private lateinit var progressDialog: ProgressDialog
    private var odoValue=0
    private var odoTime=""
    private var odoUnit=""
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        super.onCreate(savedInstanceState)
        binding= FragmentOdometerHistoryBinding.inflate(layoutInflater)
        progressDialog= Constants.getProgressDialog(requireActivity())
        observeOdometerStatus()
        setOnClicks()
        return binding.root
    }

    private fun observeOdometerStatus() {
        vehicleDetailsViewModel.vehicleDetails.observe(viewLifecycleOwner, Observer {
            if (it.allMeters.isNotEmpty()) {
                haveOdometer= true
                binding.linEmptyOdometers.visibility= View.GONE
                val odometerAdapter= OdometerAdapter(it.allMeters)
                binding.rvOdometers.layoutManager= LinearLayoutManager(context)
                binding.rvOdometers.adapter= odometerAdapter
            }else{
                haveOdometer= false
                binding.linEmptyOdometers.visibility= View.VISIBLE
                binding.rvOdometers.visibility= View.GONE
            }
        })
    }

    private fun setOnClicks() {
        binding.btReportOdometer.setOnClickListener {
            if (haveOdometer) {
              vehicleDetailsViewModel.vehicleDetails.observe(viewLifecycleOwner,
                Observer {
                    odoValue= it.latestMeter?.value!!
                    odoUnit= it.latestMeter.primaryMeter!!
                    odoTime= it.latestMeter.timeAgo!!
                })
            val intent = Intent(requireActivity(), SubmitOdometerActivity::class.java)
            intent.putExtra("odoValue",odoValue)
            intent.putExtra("odoUnit",odoUnit)
            intent.putExtra("odoTimeAgo",odoTime)
            startActivity(intent)
            }else{
                requireActivity().showErrorAlert(getString(R.string.odometer_history))
            }
        }
    }
}