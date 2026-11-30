package com.silkysys.driver.app.authentication.main.tasks.fragment

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.main.tasks.GetTasksStatus
import com.silkysys.driver.app.authentication.main.tasks.GetTasksViewModel
import com.silkysys.driver.app.authentication.main.tasks.adapter.HomePagerAdapter
import com.silkysys.driver.app.tasks.map.activity.MapActivity
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.utility.SavePref
import com.silkysys.driver.databinding.FragmentHomeBinding
import com.silkysys.driver.domain.tasks.allTasks.entity.GetTasksEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@AndroidEntryPoint
class HomeTasksFragment : Fragment() {
    private val tasksViewModel: GetTasksViewModel by activityViewModels()
    @Inject
    lateinit var savePref: SavePref
    private lateinit var binding: FragmentHomeBinding
    private lateinit var progressDialog: ProgressDialog
     override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?):View{
        binding = FragmentHomeBinding.inflate(inflater)
        progressDialog= Constants.getProgressDialog(requireActivity())
        setView()
        observeGetTasks()
        return binding.root
    }
    private fun setView() {
        binding.floatingActionButton.setOnClickListener {
            val i = Intent(requireActivity(), MapActivity::class.java)
            startActivity(i)
        }
        /// init pager
        val adapter = HomePagerAdapter(requireActivity().supportFragmentManager, lifecycle)
        binding.viewpagerMain.adapter = adapter
        if (savePref.language== "ar")
            binding.viewpagerMain.layoutDirection= View.LAYOUT_DIRECTION_RTL
        else
            binding.viewpagerMain.layoutDirection= View.LAYOUT_DIRECTION_LTR
        val completed= arguments?.getBoolean("completed")
        if (completed == true)
            binding.viewpagerMain.currentItem=1
        val statusArray = arrayOf(getString(R.string.open),getString(R.string.completed),getString(R.string.canceled))
        TabLayoutMediator( binding.tabsMain, binding.viewpagerMain ) { tab, position ->
            tab.text = statusArray[position]
        }.attach()
        // if user doesn't have vehicle we shouldn't show map screen
            binding.floatingActionButton.isVisible= savePref.hasVehicle
    }

    private fun observeGetTasks(){
        tasksViewModel.tasksStatus.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach{result-> handleResult(result)}
            .launchIn(lifecycleScope)
    }

    private fun handleResult(result: GetTasksStatus) {
        when(result){
            is GetTasksStatus.Init -> Unit
            is GetTasksStatus.SuccessTasks -> handleSuccessTasks(result.getTasksEntity)
            is GetTasksStatus.ErrorTasks -> requireActivity().showErrorAlert(result.getTasksResponse.message)
            is GetTasksStatus.SetLoading -> handleLoading(result.loading)
            is GetTasksStatus.ShowError -> {
                requireActivity().showErrorAlert(getString(R.string.api_request_error))
                Log.i("error in getTasks",result.message)
            }
        }
    }
    private fun handleSuccessTasks(tasksEntity: GetTasksEntity) {
    }

    private fun handleLoading(loading: Boolean) {
        if (loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }

    override fun onResume() {
        super.onResume()
        tasksViewModel.getAllTasks()
    }

}