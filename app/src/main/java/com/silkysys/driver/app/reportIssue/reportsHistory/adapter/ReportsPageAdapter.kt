package com.silkysys.driver.app.reportIssue.reportsHistory.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.fragment.app.FragmentStatePagerAdapter
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.silkysys.driver.R
import com.silkysys.driver.app.reportIssue.reportsHistory.fragment.ClosedIssuesFragment
import com.silkysys.driver.app.reportIssue.reportsHistory.fragment.OpenedIssuesFragment
import com.silkysys.driver.app.reportIssue.reportsHistory.fragment.ResolvedIssuesFragment
import com.silkysys.driver.domain.reportIssue.reportsHistory.entity.ReportsHistoryEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 11/6/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ReportsPageAdapter(private val reportsHistoryEntity: ReportsHistoryEntity,
                         fragmentManager: FragmentManager,
                         lifecycle: Lifecycle): FragmentStateAdapter(fragmentManager,lifecycle){
    override fun getItemCount(): Int {
        return 3
    }

    override fun createFragment(position: Int): Fragment {
        return when(position){
            0 -> OpenedIssuesFragment(reportsHistoryEntity.opened)
            1 -> ClosedIssuesFragment(reportsHistoryEntity.closed)
            else -> ResolvedIssuesFragment(reportsHistoryEntity.resolved)
        }
    }
}