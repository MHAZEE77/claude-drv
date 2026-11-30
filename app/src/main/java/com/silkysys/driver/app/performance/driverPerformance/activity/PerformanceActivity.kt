package com.silkysys.driver.app.performance.driverPerformance.activity

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.silkysys.driver.R
import com.silkysys.driver.app.performance.driverPerformance.PerformanceState
import com.silkysys.driver.app.performance.driverPerformance.PerformanceViewModel
import com.silkysys.driver.app.utility.BaseActivityWithSideMenu
import com.silkysys.driver.app.utility.Constants
//import com.silkysys.driver.temp.app.mainApplication
import com.silkysys.driver.databinding.ActivityPerformanceBinding
import com.silkysys.driver.domain.performance.showPerformance.entity.PerformanceEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class PerformanceActivity : BaseActivityWithSideMenu() {
    private  val performanceViewModel: PerformanceViewModel by viewModels()
    private lateinit var binding: ActivityPerformanceBinding
    private lateinit var progressDialog: ProgressDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPerformanceBinding.inflate(layoutInflater)
        progressDialog= Constants.getProgressDialog(this)
        performanceViewModel.getPerformance()
        observePerformance()
        setContentView(binding.root)
    }

    private fun observePerformance() {
        performanceViewModel.performanceState.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach { result-> handleResult(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleResult(result: PerformanceState) {
        when(result){
            is PerformanceState.Init -> Unit
            is PerformanceState.SuccessPerformance -> handleSuccessPerformance(result.performanceEntity)
            is PerformanceState.ErrorPerformance -> showErrorAlert(getString(R.string.api_request_error))
            is PerformanceState.SetLoading -> handleLoading(result.loading)
            is PerformanceState.ShowPerformanceError -> {
                Log.i("error in performance", result.message)
                showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }
    private fun handleSuccessPerformance(performanceEntity: PerformanceEntity){
        binding.tvDriverBalance.text= performanceEntity.payment.cod
        binding.tvTasksCount.text= performanceEntity.tasksCount.toString()
        binding.tvCanceledCount.text= performanceEntity.tasks.canceled.toString()
        binding.tvPendingCount.text= performanceEntity.tasks.assigned.toString()
        binding.tvCompletedCount.text= performanceEntity.tasks.completed.toString()
        binding.tvCodAmount.text= performanceEntity.payment.cod
        binding.tvPosAmount.text= performanceEntity.payment.pos
        binding.pbTasks.max =performanceEntity.tasksCount
        Constants.setProgressAnimate(binding.pbTasks,performanceEntity.tasks.completed+performanceEntity.tasks.canceled)
    }

    private fun handleLoading(loading: Boolean) {
        if(loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }

    override fun setToolBarSetting() {
        baseTitle.text = getString(R.string.nav_performance)
    }
    override fun onResume() {
        super.onResume()
        Constants.unCheckedMenuItems(navigationView)
        navigationView.menu.getItem(1).subMenu?.getItem(2)?.isChecked = true
    }
}