package com.silkysys.driver.app.tasks.taskDetails.fragment

import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.silkysys.driver.R
import com.silkysys.driver.app.tasks.taskDetails.CancelReasonsStatus
import com.silkysys.driver.app.tasks.taskDetails.CancelStatus
import com.silkysys.driver.app.tasks.taskDetails.CancelSubReasonsStatus
import com.silkysys.driver.app.tasks.taskDetails.TaskDetailsViewModel
import com.silkysys.driver.app.tasks.taskDetails.adapter.ReasonsAdapter
import com.silkysys.driver.app.tasks.taskDetails.adapter.SubReasonsAdapter
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.utility.Utility
import com.silkysys.driver.data.tasks.cancelTask.dto.CancelTaskRequest
import com.silkysys.driver.databinding.FragmentCancelBottomSheetBinding
import com.silkysys.driver.domain.tasks.cancelReasons.entity.CancelReasonsEntity
import com.silkysys.driver.domain.tasks.cancelSubReasons.entity.CancelSubReasonsEntity
import com.silkysys.driver.domain.tasks.cancelTask.entity.CancelTaskEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.extension.showSuccessAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class CancelBottomSheetFragment : BottomSheetDialogFragment(),
    ReasonsAdapter.ReasonClick, SubReasonsAdapter.ReasonClick  {
    private lateinit var binding: FragmentCancelBottomSheetBinding
    private val taskDetailsViewModel : TaskDetailsViewModel by activityViewModels()
    private lateinit var progressDialog: ProgressDialog
    private var remarkId: Int=0
    private lateinit var remarkValue: String
    private var taskId: Int=0
    private lateinit var latitude: String
    private lateinit var longitude: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View{
        // Inflate the layout for this fragment
        binding= FragmentCancelBottomSheetBinding.inflate(inflater)
        return binding.root
    }

    override fun getTheme(): Int {
        return R.style.AppBottomSheetDialogTheme
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        progressDialog= Constants.getProgressDialog(requireActivity())
        val bundle= arguments
        observeReasons()
        observeSubReasons()
        observeCancelTask()
        setOnClicks()
        taskDetailsViewModel.getCancelReasons()
        // bottom sheet behavior
        val behavior = BottomSheetBehavior.from(view.parent as View)
        behavior.peekHeight = BottomSheetBehavior.PEEK_HEIGHT_AUTO
        // get values from parent activity
        if (bundle != null) {
            taskId= bundle.getInt("taskId")
            latitude= bundle.getString("latitude","")
            longitude= bundle.getString("longitude","")
        }
    }
    private fun handleLoading(loading: Boolean) {
        if (loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }
    private fun observeReasons() {
        taskDetailsViewModel.reasonStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach {result->  handleReasons(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleReasons(result: CancelReasonsStatus) {
        when(result){
            is CancelReasonsStatus.Init -> Unit
            is CancelReasonsStatus.SuccessReasons -> handleSuccessReasons(result.cancelReasonsEntity)
            is CancelReasonsStatus.ErrorReasons -> requireActivity().showErrorAlert(result.cancelReasonsResponse.message)
            is CancelReasonsStatus.SetReasonsLoading -> handleLoading(result.loading)
            is CancelReasonsStatus.ShowReasonsError -> {
                Log.i("error in getReasons", result.message)
                requireActivity().showErrorAlert(result.message)
            }
        }
    }

    private fun handleSuccessReasons(cancelReasonsEntity: CancelReasonsEntity) {
        binding.btSubmitCancellation.visibility= View.GONE
        binding.ivBackShowBottomSheet.visibility= View.GONE
        val reasonsAdapter = ReasonsAdapter(cancelReasonsEntity.reasons,this)
        binding.rvReasons.layoutManager= LinearLayoutManager(context)
        binding.rvReasons.adapter= reasonsAdapter
    }
    private fun observeSubReasons() {
        taskDetailsViewModel.subReasonStatus.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach { result -> handleSubReasons(result) }
            .launchIn(lifecycleScope)
    }
    private fun handleSubReasons(result: CancelSubReasonsStatus) {
        when(result){
            is CancelSubReasonsStatus.Init -> Unit
            is CancelSubReasonsStatus.SuccessSubReasons -> handleSuccessSubReasons(result.cancelSubReasonsEntity)
            is CancelSubReasonsStatus.ErrorSubReasons -> requireActivity().showErrorAlert(result.cancelSubReasonsResponse.message)
            is CancelSubReasonsStatus.SetSubReasonsLoading -> handleLoading(result.loading)
            is CancelSubReasonsStatus.ShowSubReasonsError -> {
                Log.i("error in getSubReasons",result.message)
                requireActivity().showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }
    private fun handleSuccessSubReasons(cancelSubReasonsEntity: CancelSubReasonsEntity) {
        binding.btSubmitCancellation.visibility = View.VISIBLE
        binding.ivBackShowBottomSheet.visibility= View.VISIBLE
        val subReasonsAdapter= SubReasonsAdapter(cancelSubReasonsEntity.reasons,this)
        binding.rvReasons.adapter= subReasonsAdapter
        binding.rvReasons.layoutManager= LinearLayoutManager(context)
    }
    private fun observeCancelTask() {
        taskDetailsViewModel.cancelStatus.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach { result-> handleCancel(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleCancel(result: CancelStatus) {
        when(result){
            is CancelStatus.Init -> Unit
            is CancelStatus.SuccessCancel -> handleSuccessCancel(result.cancelTaskEntity)
            is CancelStatus.ErrorCancel -> requireActivity().showErrorAlert(result.cancelTaskResponse.message)
            is CancelStatus.SetCancelLoading -> handleLoading(result.loading)
            is CancelStatus.ShowCancelError -> {
                Log.i("error in cancel task",result.message)
                requireActivity().showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }

    private fun handleSuccessCancel(cancelTaskEntity: CancelTaskEntity) {
        requireActivity().showSuccessAlert(cancelTaskEntity.message){
            requireActivity().finish()
        }
    }
    override fun reasonOnClick(reasonId: Int) {
        taskDetailsViewModel.getSubCancelReasons(reasonId)
    }

    override fun subReasonOnClick(subReason: CancelSubReasonsEntity.Reasons) {
        remarkId= subReason.id
        remarkValue= subReason.name
    }
    private fun setOnClicks() {
        binding.btSubmitCancellation.setOnClickListener {
            if (remarkId != 0) {
                taskDetailsViewModel.cancelTask(
                    taskId, CancelTaskRequest(
                        latitude,
                        longitude,
                        Utility.getCurrentDateTime(),
                        remarkId.toString(),
                        remarkValue
                    )
                )
            } else
                Toast.makeText(requireActivity(),getString(R.string.select_ex_reason), Toast.LENGTH_LONG).show()
        }
        binding.ivBackShowBottomSheet.setOnClickListener {
            remarkId = 0
            binding.ivBackShowBottomSheet.visibility = View.GONE
            binding.btSubmitCancellation.visibility = View.GONE
            taskDetailsViewModel.getCancelReasons()
        }
    }
}