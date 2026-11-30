package com.silkysys.driver.app.deliverySheet.showDeliverySheet.adapter

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.silkysys.driver.R
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.fragment.AssignedFragment
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.fragment.ConfirmedFragment
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.fragment.PendingFragment
import com.silkysys.driver.domain.deliverySheet.showDeliverySheet.entity.ShowDeliverySheetEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 7/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

class DeliverySheetPageAdapter(private val canAccept: Int,fragmentManager: FragmentManager,
                               lifecycle: Lifecycle): FragmentStateAdapter(fragmentManager,lifecycle) {
    override fun createFragment(position: Int): Fragment {
        return if (canAccept == 1) {
            when (position) {
                0 -> PendingFragment()
                1 -> AssignedFragment()
                else -> ConfirmedFragment()
            }
        } else {
            when (position) {
                0 -> AssignedFragment()
                else -> ConfirmedFragment()
            }
        }
    }
    override fun getItemCount(): Int {
       return if(canAccept==0) 2 else 3
    }
}