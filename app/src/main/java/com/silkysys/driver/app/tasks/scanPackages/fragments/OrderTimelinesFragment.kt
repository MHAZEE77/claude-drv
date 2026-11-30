package com.silkysys.driver.app.tasks.scanPackages.fragments

import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.silkysys.driver.R
import com.silkysys.driver.app.tasks.scanPackages.ScanPackagesViewModel
import com.silkysys.driver.app.tasks.scanPackages.TimelineState
import com.silkysys.driver.app.tasks.scanPackages.activity.ScanPackagesActivity
import com.silkysys.driver.app.tasks.scanPackages.adapter.TimelineAdapter
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.databinding.FragmentOrderTimelinesBinding
import com.silkysys.driver.domain.tasks.timeline.entity.TimelineEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class OrderTimelinesFragment : Fragment() {

    private lateinit var binding: FragmentOrderTimelinesBinding
    private val viewModel by viewModels<ScanPackagesViewModel>()
    private var taskId: Int = 0
    private lateinit var progressDialog: ProgressDialog

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentOrderTimelinesBinding.inflate(inflater)
        taskId = (requireActivity() as ScanPackagesActivity).getTask()
        progressDialog = Constants.getProgressDialog(requireActivity())
        getTimelineData(taskId)
        observeToGetTimelineData()
        return binding.root
    }

    private fun observeToGetTimelineData() {
        viewModel.timeLineStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result ->
                handleTimeLineResult(result)
            }.launchIn(lifecycleScope)
    }

    private fun handleTimeLineResult(result: TimelineState) {
        when (result) {
            is TimelineState.Init -> Unit
            is TimelineState.ErrorGetTimeline -> {
                requireActivity().showErrorAlert(result.error.message)
            }

            is TimelineState.SetLoadingTimeline -> {
                handleLoading(result.isLoading)
            }

            is TimelineState.ShowIssueGetTimeline -> {
                Log.d("ISSUE-TIMELINE", "handleTimeLine : ${result.message}")
                requireActivity().showErrorAlert(result.message)
            }

            is TimelineState.SuccessGetTimeline -> {
                handleSuccessTimeline(result.response)

            }
        }
    }

    private fun handleSuccessTimeline(response: TimelineEntity) {
        binding.apply {
            rvTimeline.visibility = View.VISIBLE
            rvTimeline.layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            rvTimeline.adapter = TimelineAdapter(response.timeLineList)
        }
    }

    private fun handleLoading(loading: Boolean) {
        if (loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }

    private fun getTimelineData(taskId: Int) {
        viewModel.getTimeline(taskId)
    }

}