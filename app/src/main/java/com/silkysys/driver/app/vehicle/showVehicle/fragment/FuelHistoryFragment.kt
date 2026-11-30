package com.silkysys.driver.app.vehicle.showVehicle.fragment

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.silkysys.driver.app.vehicle.showVehicle.VehicleDetailsViewModel
import com.silkysys.driver.app.vehicle.showVehicle.adapter.FuelAdapter
import com.silkysys.driver.app.vehicle.showVehicle.adapter.OdometerAdapter
import com.silkysys.driver.app.vehicle.submitFuel.activity.SubmitFuelActivity
import com.silkysys.driver.databinding.FragmentFuelHistoryBinding

class FuelHistoryFragment : Fragment() {
   lateinit var binding: FragmentFuelHistoryBinding
    private val vehicleDetailsViewModel: VehicleDetailsViewModel by activityViewModels()
    private var fuelValue=""
    private var fuelTime=""
    private var fuelUnit=""
    override fun onCreateView(inflater: LayoutInflater,
                              container: ViewGroup?,savedInstanceState: Bundle?): View{
        // Inflate the layout for this fragment
        binding=  FragmentFuelHistoryBinding.inflate(layoutInflater)
        observeFuelStatus()
        setOnClicks()
        return binding.root
    }
    private fun observeFuelStatus() {
        vehicleDetailsViewModel.vehicleDetails.observe(viewLifecycleOwner, Observer {
            if (it.allFuel.isNotEmpty()) {
                fuelValue= it.latestFuel?.addedFuel.toString()
                fuelUnit= it.latestFuel?.fuelUnit.toString()
                fuelTime= it.latestFuel?.timeAgo.toString()
                binding.linEmptyFuel.visibility= View.GONE
                val fuelAdapter= FuelAdapter(it.allFuel)
                binding.rvFuelValues.layoutManager= LinearLayoutManager(context)
                binding.rvFuelValues.adapter= fuelAdapter
            }else{
                binding.linEmptyFuel.visibility= View.VISIBLE
                binding.rvFuelValues.visibility= View.GONE
            }
        })
    }
    private fun setOnClicks() {
        binding.btReportFuel.setOnClickListener {
            val intent = Intent(requireActivity(),SubmitFuelActivity::class.java)
            intent.putExtra("fuelValue",fuelValue)
            intent.putExtra("fuelUnit",fuelUnit)
            intent.putExtra("fuelTimeAgo",fuelTime)
            startActivity(intent)
        }
    }
}