package com.silkysys.driver.app.deliverySheet.showDeliverySheet.fragment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.silkysys.driver.R
import com.silkysys.driver.app.deliverySheet.confirmSheet.activity.ConfirmDeliverySheetActivity
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.ShowDeliverySheetViewModel
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.adapter.AssignedAdapter
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.adapter.PendingAdapter
import com.silkysys.driver.databinding.FragmentAssignedBinding
import com.silkysys.driver.databinding.FragmentPendingBinding
import com.silkysys.driver.domain.deliverySheet.showDeliverySheet.entity.ShowDeliverySheetEntity

class AssignedFragment : Fragment(), AssignedAdapter.OnClickListener {
    private val assignedViewModel: ShowDeliverySheetViewModel by activityViewModels()
    private lateinit var binding: FragmentAssignedBinding
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        binding= FragmentAssignedBinding.inflate(layoutInflater)
        assignedViewModel.deliverySheet.observe(viewLifecycleOwner, Observer {
            if (it.assigned.isNotEmpty()) {
                binding.assignedEmptyContainer.visibility = View.GONE
                val assignedAdapter = AssignedAdapter(this, it.assigned)
                binding.rvAssigned.layoutManager = LinearLayoutManager(context)
                binding.rvAssigned.adapter = assignedAdapter
            }else{
                binding.assignedEmptyContainer.visibility = View.VISIBLE
                binding.rvAssigned.visibility= View.GONE
            }
         })
        return binding.root
    }

    override fun onClick(showSheetEntity: ShowDeliverySheetEntity.Assigned) {
         val intent= Intent(requireContext(),ConfirmDeliverySheetActivity::class.java)
         intent.putExtra("code",showSheetEntity.code)
         startActivity(intent)
    }
}