package com.silkysys.driver.app.authentication.main.tasks.fragment

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.silkysys.driver.app.authentication.main.tasks.GetTasksViewModel
import com.silkysys.driver.app.authentication.main.tasks.adapter.HomeOpenTripsAdapter
import com.silkysys.driver.app.tasks.scanPackages.activity.ScanPackagesActivity
import com.silkysys.driver.databinding.FragmentCompletedTasksBinding

class CompletedTasksFragment : Fragment() {
    private val tasksViewModel: GetTasksViewModel by activityViewModels()
    private lateinit var binding: FragmentCompletedTasksBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCompletedTasksBinding.inflate(layoutInflater)

        tasksViewModel.tasks.observe(viewLifecycleOwner) {
            if (it.completedTasksList.isNotEmpty()) {
                binding.linEmptyContainer.visibility = View.GONE
                binding.rvNotStartedTasks.visibility = View.VISIBLE
                binding.rvNotStartedTasks.layoutManager = LinearLayoutManager(context)
                val adapter = HomeOpenTripsAdapter(it.completedTasksList,
                    HomeOpenTripsAdapter.AdapterType.COMPLETED_TASKS,
                    onCompleteOrderClick = { taskId ->
                        goToScanPackagesScreen(taskId = taskId)
                    })
                binding.rvNotStartedTasks.adapter = adapter
            } else {
                binding.linEmptyContainer.visibility = View.VISIBLE
                binding.rvNotStartedTasks.visibility = View.GONE
            }
        }
        return binding.root
    }

    private fun goToScanPackagesScreen(taskId: Int) {
        val intent = Intent(requireContext(), ScanPackagesActivity::class.java)
        intent.putExtra("taskId", taskId)
        startActivity(intent)
    }
}