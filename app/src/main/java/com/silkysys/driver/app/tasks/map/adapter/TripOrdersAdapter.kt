package com.silkysys.driver.app.tasks.map.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R
import com.silkysys.driver.databinding.ItemTripBinding
import com.silkysys.driver.domain.tasks.sortOrder.entity.SortOrderEntity

class TripOrdersAdapter(
    private val tripOrders: List<SortOrderEntity.OrderItem?>?,
    private val onLoadButtonClick: (String?) -> Unit
) : RecyclerView.Adapter<TripOrdersAdapter.TripOrdersViewHolder>() {


    inner class TripOrdersViewHolder(val itemBinding: ItemTripBinding) :
        ViewHolder(itemBinding.root) {
        @SuppressLint("SetTextI18n")
        fun bind(currentItem: SortOrderEntity.OrderItem) {
            itemBinding.apply {
                tripHeader.apply {
                    orderPrice.text = currentItem.codAmount
                    orderNumber.text =  currentItem.code
                    tripTime.text = currentItem.estmiatedDeliveryTime
                    tripDistance.text = currentItem.estimatedDeliveryDistance
                    orderAddress.text = currentItem.deliveryAddress
                    packageCount.text =
                        itemBinding.root.context.getString(R.string.packages_label, currentItem.quantity)
                }
                buttonLoad.setOnClickListener {
                    onLoadButtonClick.invoke(currentItem.code)
                }
            }

        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TripOrdersViewHolder {
        val itemBinding =
            ItemTripBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TripOrdersViewHolder(itemBinding)
    }

    override fun getItemCount(): Int = tripOrders?.size?:0

    override
    fun onBindViewHolder(holder: TripOrdersViewHolder, position: Int) {
        val currentItem = tripOrders?.get(position)
        if (currentItem != null) {
            holder.bind(currentItem)
        }
    }
}