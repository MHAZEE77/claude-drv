package com.silkysys.driver.app.tasks.scanPackages.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.silkysys.driver.R
import com.silkysys.driver.app.tasks.scanPackages.adapter.TimelinePagerAdapter
import com.silkysys.driver.app.utility.BaseActivity
import com.silkysys.driver.app.utility.SavePref
import com.silkysys.driver.databinding.ActivityScanPackagesBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ScanPackagesActivity : BaseActivity() {
    private lateinit var binding: ActivityScanPackagesBinding

    private var taskId: Int = 0

    @Inject
    lateinit var savePref: SavePref


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScanPackagesBinding.inflate(layoutInflater)
        binding.customTopBar.tvSharedBar.text = getString(R.string.order_detail)
        setContentView(binding.root)
        taskId = intent.getIntExtra("taskId", 0)
        binding.customTopBar.ivSharedBack.setOnClickListener {
            finish()
        }
        setupTabsWithViewPager()
        clickOnTab()

    }


    private fun setupTabsWithViewPager() {
        val adapter = TimelinePagerAdapter(supportFragmentManager, lifecycle)
        binding.viewPager.adapter = adapter
        if (savePref.language == "ar")
            binding.viewPager.layoutDirection = View.LAYOUT_DIRECTION_RTL
        else
            binding.viewPager.layoutDirection = View.LAYOUT_DIRECTION_LTR
        val statusArray = arrayOf(getString(R.string.order_detail), getString(R.string.timeline))
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = statusArray[position]
        }.attach()

    }

    private fun clickOnTab(){
        binding.tabLayout.addOnTabSelectedListener(object :TabLayout.OnTabSelectedListener{
            override fun onTabSelected(tab: TabLayout.Tab?) {
              changeTabTitle(tab?.position)
            }

            override fun onTabUnselected(p0: TabLayout.Tab?) {}

            override fun onTabReselected(tab: TabLayout.Tab?) {
                changeTabTitle(tab?.position)
            }

        })
    }
    private fun changeTabTitle(position:Int?){
        when(position){
            0->{
                binding.customTopBar.tvSharedBar.text = getString(R.string.order_detail)
            }
            else ->{
                binding.customTopBar.tvSharedBar.text = getString(R.string.timeline)
            }
        }
    }

    fun getTask() = taskId

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Set result indicating that the activity was finished without completing the scan
        val resultIntent = Intent()
        setResult(Activity.RESULT_CANCELED, resultIntent)
        super.onBackPressed()
    }

}