package com.silkysys.driver.app.reportIssue.reportsHistory.activity

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.navigation.Navigation
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import com.silkysys.driver.R
import com.silkysys.driver.app.utility.BaseActivityWithSideMenu
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.databinding.ActivityReportIssueBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ReportsActivity : BaseActivityWithSideMenu() {

     private lateinit var binding: ActivityReportIssueBinding
       @SuppressLint("SuspiciousIndentation")
       override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportIssueBinding.inflate(layoutInflater)
        setContentView(binding.root)
        if(intent.getBooleanExtra("quickAdd",false)){
            val navController = Navigation.findNavController(this, R.id.reportsNavHost)
            navController.navigate(R.id.action_reportsHistoryFragment_to_reportTypesFragment)
        }
     }

    override fun setToolBarSetting() {
        baseTitle.text=getString(R.string.nav_report_issue)
    }
    override fun onResume() {
        super.onResume()
        Constants.unCheckedMenuItems(navigationView)
        navigationView.menu.getItem(0).subMenu?.getItem(2)?.isChecked = true
    }
}