package com.silkysys.driver.app.deliverySheet.showDeliverySheet.fragment

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.silkysys.driver.R
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.ShowDeliverySheetViewModel
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.adapter.PendingAdapter
import com.silkysys.driver.data.deliverySheet.assignSheet.dto.AssignSheetRequest
import com.silkysys.driver.databinding.FragmentPendingBinding
import com.silkysys.driver.domain.deliverySheet.showDeliverySheet.entity.ShowDeliverySheetEntity

class PendingFragment : Fragment(), PendingAdapter.OnClickListener {
    private val pendingViewModel: ShowDeliverySheetViewModel by activityViewModels()
     private lateinit var binding: FragmentPendingBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPendingBinding.inflate(layoutInflater)
         // Inflate the layout for this fragment
        pendingViewModel.deliverySheet.observe(viewLifecycleOwner, Observer {
            // updating data in displayMsg
            if (it.pending.isNotEmpty()) {
                val pendingAdapter = PendingAdapter(it.pending, this)
                binding.rvPending.layoutManager = LinearLayoutManager(context)
                binding.rvPending.adapter = pendingAdapter
            }else{
                binding.pendingEmptyContainer.visibility = View.VISIBLE
                binding.rvPending.visibility= View.GONE
            }
            })
        return binding.root
    }

     @SuppressLint("SetTextI18n", "ServiceCast")
     override fun onClick(pending: ShowDeliverySheetEntity.Pending){
        val assignDialog= Dialog(requireContext())
        assignDialog.setContentView(R.layout.assign_sheet_dialog)
         val sheetCode= assignDialog.findViewById<TextView>(R.id.tv_assignCode)
         val copy= assignDialog.findViewById<ImageView>(R.id.iv_copy)
         val sheetPieces= assignDialog.findViewById<TextView>(R.id.tv_assignPieces)
         val sheetDateTime= assignDialog.findViewById<TextView>(R.id.tv_assignDateTime)
         val assignSheetToMe= assignDialog.findViewById<Button>(R.id.iv_assignBT)
         val cancelAssign= assignDialog.findViewById<Button>(R.id.iv_cancelBT)
         sheetCode.text= "#"+pending.code
         sheetPieces.text= pending.pieces.plus(getString(R.string.piecesLabel))
         sheetDateTime.text= pending.created_at
         copy.setOnClickListener {
                 val clipboardManager = activity?.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                 val clipData = ClipData.newPlainText("text", pending.code)
                 clipboardManager.setPrimaryClip(clipData)
             Toast.makeText(context,pending.code.plus(getString(R.string.code_copied)), Toast.LENGTH_LONG).show()

         }
         assignSheetToMe.setOnClickListener {
             assignDialog.dismiss()
             pendingViewModel.assignDeliverySheet(AssignSheetRequest(pending.code))
         }
         cancelAssign.setOnClickListener {
             assignDialog.dismiss()
         }
         assignDialog.window?.setLayout(
             ViewGroup.LayoutParams.MATCH_PARENT,
             ViewGroup.LayoutParams.WRAP_CONTENT)
         assignDialog.window?.attributes?.windowAnimations = R.style.animation
         assignDialog.show()
     }

 }