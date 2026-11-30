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
import androidx.recyclerview.widget.RecyclerView.LayoutManager
import com.silkysys.driver.R
import com.silkysys.driver.app.deliverySheet.confirmSheet.activity.ConfirmDeliverySheetActivity
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.ShowDeliverySheetViewModel
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.adapter.AssignedAdapter
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.adapter.ConfirmedAdapter
import com.silkysys.driver.databinding.FragmentConfirmedBinding
import com.silkysys.driver.domain.deliverySheet.showDeliverySheet.entity.ShowDeliverySheetEntity

class ConfirmedFragment : Fragment(), ConfirmedAdapter.OnClickListener {

    private lateinit var binding: FragmentConfirmedBinding
    private val confirmedViewModel: ShowDeliverySheetViewModel by activityViewModels()
    override fun onCreateView(inflater: LayoutInflater,
                              container: ViewGroup?,savedInstanceState: Bundle?): View {
        binding = FragmentConfirmedBinding.inflate(layoutInflater)
        confirmedViewModel.deliverySheet.observe(viewLifecycleOwner, Observer {
            if (it.confirmed.isNotEmpty()){
            val confirmedAdapter= ConfirmedAdapter(this,it.confirmed)
            binding.rvConfirmed.layoutManager= LinearLayoutManager(context)
            binding.rvConfirmed.adapter= confirmedAdapter
            }else{
                binding.confirmedEmptyContainer.visibility = View.VISIBLE
                binding.rvConfirmed.visibility= View.GONE
            }
         })
        return binding.root
    }
    override fun onClick(showSheetEntity: ShowDeliverySheetEntity.Confirmed) {
        val intent= Intent(requireContext(), ConfirmDeliverySheetActivity::class.java)
        intent.putExtra("code",showSheetEntity.code)
        startActivity(intent)
    }
}