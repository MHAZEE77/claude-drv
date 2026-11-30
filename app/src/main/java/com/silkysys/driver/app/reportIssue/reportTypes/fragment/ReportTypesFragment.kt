package com.silkysys.driver.app.reportIssue.reportTypes.fragment

import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.LayoutManager
import com.silkysys.driver.R
import com.silkysys.driver.app.reportIssue.reportTypes.ReportTypesStatus
import com.silkysys.driver.app.reportIssue.reportTypes.ReportTypesViewModel
import com.silkysys.driver.app.reportIssue.reportTypes.adapter.TypesAdapter
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.databinding.FragmentReportTypesBinding
import com.silkysys.driver.databinding.FragmentReportsHistoryBinding
import com.silkysys.driver.domain.reportIssue.reportTypes.entity.ReportTypesEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class ReportTypesFragment : Fragment(), TypesAdapter.ClickOnType {
    private lateinit var binding: FragmentReportTypesBinding
    private lateinit var progressDialog: ProgressDialog
    private lateinit var typesRecycler: RecyclerView
    private lateinit var typesAdapter: TypesAdapter
    private val reportTypesViewModel: ReportTypesViewModel by viewModels()
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        binding= FragmentReportTypesBinding.inflate(layoutInflater,container,false)
        progressDialog= Constants.getProgressDialog(requireActivity())
        reportTypesViewModel.getReportTypes()
        observeGetTypes()
        return binding.root
    }

    private fun observeGetTypes() {
        reportTypesViewModel.reportStatus.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach { result -> handleResult(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleResult(result: ReportTypesStatus) {
        when(result){
            is ReportTypesStatus.Init -> Unit
            is ReportTypesStatus.SuccessReportTypes -> handleSuccessTypes(result.reportTypesEntity)
            is ReportTypesStatus.ErrorReportTypes -> requireActivity().showErrorAlert(result.reportTypesResponse.message)
            is ReportTypesStatus.SetLoading -> handleLoading(result.loading)
            is ReportTypesStatus.ShowError -> {
                Log.i("error in get types",result.message)
                requireActivity().showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as AppCompatActivity).supportActionBar?.hide()
         binding.bar.tvBarTitle.text=getString(R.string.choose_issue_type)
        binding.bar.ivBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun handleSuccessTypes(reportTypesEntity: ReportTypesEntity) {
        typesAdapter= TypesAdapter(reportTypesEntity.types,this)
        binding.rvTypes.layoutManager= GridLayoutManager(requireContext(),2)
        binding.rvTypes.adapter= typesAdapter
    }

    private fun handleLoading(loading: Boolean) {
        if(loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }

    override fun onTypeClick(type: ReportTypesEntity.ReportTypes) {
        val action = ReportTypesFragmentDirections.actionReportTypesFragmentToSubmitReportFragment(type.id)
        findNavController().navigate(action)
    }
}