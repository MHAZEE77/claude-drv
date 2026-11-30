package com.silkysys.driver.app.tasks.scanPackages.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.silkysys.driver.app.tasks.scanPackages.fragments.OrderTimelinesFragment
import com.silkysys.driver.app.tasks.scanPackages.fragments.ScanPackageFragment

class TimelinePagerAdapter(fragmentManager: FragmentManager, lifecycle: Lifecycle) :
    FragmentStateAdapter(fragmentManager, lifecycle) {
    override fun getItemCount(): Int {
        return 2
    }

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> {
                ScanPackageFragment()
            }
            1 -> {
                OrderTimelinesFragment()
            }
            else -> {
                throw IllegalArgumentException("Unknown position")
            }
        }
    }

}