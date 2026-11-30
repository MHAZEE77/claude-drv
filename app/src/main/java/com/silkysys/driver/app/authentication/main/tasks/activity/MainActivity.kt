package com.silkysys.driver.app.authentication.main.tasks.activity

import android.os.Bundle
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.main.tasks.fragment.HomeTasksFragment
import com.silkysys.driver.databinding.ActivityMainBinding
import com.silkysys.driver.app.utility.*

open class MainActivity : BaseActivityWithSideMenu() {

    private lateinit var binding: ActivityMainBinding
    override fun setToolBarSetting() {
        baseTitle.text= getString(R.string.nav_tasks)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityMainBinding.inflate(layoutInflater)
        setListTasksFragment()
        setContentView(binding.root)
    }
    private fun setListTasksFragment() {
        val homeTasksFragment= HomeTasksFragment()
        val bundle= Bundle()
        bundle.putBoolean("completed",intent.getBooleanExtra("completed",false))
        homeTasksFragment.arguments= bundle
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, homeTasksFragment).commit()
    }
    override fun onResume() {
        super.onResume()
        Constants.unCheckedMenuItems(navigationView)
        navigationView.menu.getItem(0).subMenu?.getItem(1)?.isChecked = true
    }
}