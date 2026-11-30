package com.silkysys.driver.app.reportIssue.reportsHistory.fragment

  import android.app.ProgressDialog
 import android.os.Bundle
  import android.util.Log
 import android.view.LayoutInflater
 import android.view.View
 import android.view.ViewGroup
  import androidx.appcompat.app.AppCompatActivity
  import androidx.fragment.app.Fragment
 import androidx.fragment.app.viewModels
 import androidx.lifecycle.Lifecycle
 import androidx.lifecycle.flowWithLifecycle
 import androidx.lifecycle.lifecycleScope
 import androidx.navigation.fragment.findNavController
  import com.google.android.material.tabs.TabLayoutMediator
  import com.silkysys.driver.R
  import com.silkysys.driver.app.reportIssue.reportsHistory.ReportsHistoryViewModel
 import com.silkysys.driver.app.reportIssue.reportsHistory.ReportsStatus
  import com.silkysys.driver.app.reportIssue.reportsHistory.adapter.ReportsPageAdapter
  import com.silkysys.driver.app.utility.Constants
  import com.silkysys.driver.app.utility.SavePref
  import com.silkysys.driver.databinding.FragmentReportsHistoryBinding
  import com.silkysys.driver.domain.reportIssue.reportsHistory.entity.ReportsHistoryEntity
 import com.silkysys.driver.temp.extension.showErrorAlert
 import dagger.hilt.android.AndroidEntryPoint
 import kotlinx.coroutines.flow.launchIn
 import kotlinx.coroutines.flow.onEach
  import javax.inject.Inject


@AndroidEntryPoint
class ReportsHistoryFragment : Fragment() {
    private lateinit var binding: FragmentReportsHistoryBinding
     private lateinit var progressDialog: ProgressDialog
     @Inject
     lateinit var savePref: SavePref
    private val reportsHistoryViewModel: ReportsHistoryViewModel by viewModels()
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,savedInstanceState: Bundle?):View {
        binding= FragmentReportsHistoryBinding.inflate(layoutInflater,container,false)
        progressDialog = Constants.getProgressDialog(requireActivity())
        // Inflate the layout for this fragment
        observeGetReports()
        setOnClicks()
       return binding.root
    }
    private fun setOnClicks() {
        binding.civAddReport.setOnClickListener {
            if (savePref.hasVehicle)
                findNavController().navigate(R.id.action_reportsHistoryFragment_to_reportTypesFragment)
            else
                requireActivity().showErrorAlert(getString(R.string.no_vehicle_assigned))
        }
    }
    private fun observeGetReports() {
        reportsHistoryViewModel.reportsStatus.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach { result-> handleResult(result) }
            .launchIn(lifecycleScope)
    }
    private fun handleResult(result: ReportsStatus) {
        when(result){
            is ReportsStatus.Init -> Unit
            is ReportsStatus.SuccessReports -> handleSuccessReports(result.reportsHistoryEntity)
            is ReportsStatus.ErrorReports -> requireActivity().showErrorAlert(result.reportsHistoryResponse.message)
            is ReportsStatus.SetLoading -> handleLoading(result.loading)
            is ReportsStatus.ShowError -> {
                Log.i("Error in getReports", result.message)
                requireActivity().showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }
    private fun handleSuccessReports(reportsHistoryEntity: ReportsHistoryEntity){
        /// init pager
        val adapter = ReportsPageAdapter(reportsHistoryEntity,requireActivity().supportFragmentManager, lifecycle)
        binding.vpIssues.adapter = adapter
        if (savePref.language== "ar")
            binding.vpIssues.layoutDirection= View.LAYOUT_DIRECTION_RTL
        else
            binding.vpIssues.layoutDirection= View.LAYOUT_DIRECTION_LTR
        val statusArray = arrayOf(getString(R.string.open),
                                  getString(R.string.closed),
                                  getString(R.string.resolved))
        TabLayoutMediator(binding.tabReports, binding.vpIssues){tab,position ->
            tab.text = statusArray[position]
        }.attach()
     }

    private fun handleLoading(loading: Boolean) {
        if(loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }
    override fun onResume() {
        super.onResume()
        reportsHistoryViewModel.getReportsHistory()
        (requireActivity() as AppCompatActivity).supportActionBar?.show()
    }
}