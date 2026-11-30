package com.silkysys.driver.app.authentication.main.tasks.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.silkysys.driver.app.authentication.main.tasks.fragment.CanceledTasksFragment
import com.silkysys.driver.app.authentication.main.tasks.fragment.CompletedTasksFragment
import com.silkysys.driver.app.authentication.main.tasks.fragment.OpenTasksFragment

public class HomePagerAdapter(fragmentManager: FragmentManager, lifecycle: Lifecycle) :
        FragmentStateAdapter(fragmentManager, lifecycle) {
     override fun getItemCount(): Int {
         return 3
     }

     override fun createFragment(position: Int): Fragment {
         return when (position) {
             0 -> {
                 OpenTasksFragment()
             }
             1 -> {
                 CompletedTasksFragment()
             }
             2 -> {
                 CanceledTasksFragment()
             }
             else -> {
                 throw IllegalArgumentException("Unknown position")
             }
         }
     }

 }