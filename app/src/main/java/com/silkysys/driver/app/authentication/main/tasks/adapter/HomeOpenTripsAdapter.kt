package com.silkysys.driver.app.authentication.main.tasks.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.silkysys.driver.R
import com.silkysys.driver.app.utility.Constants.CANCELLED
import com.silkysys.driver.app.utility.Constants.COMPLETED
import com.silkysys.driver.app.utility.Constants.DELIVERED
import com.silkysys.driver.app.utility.Constants.IN_TRANSIT
import com.silkysys.driver.app.utility.Constants.LOADED
import com.silkysys.driver.app.utility.Constants.NOT_DELIVERED
import com.silkysys.driver.app.utility.Constants.SCHEDULED
import com.silkysys.driver.app.utility.Constants.STATUS_PARTIAL_DELIVERED
import com.silkysys.driver.databinding.LayoutHomeTripsBinding
import com.silkysys.driver.domain.tasks.allTasks.entity.GetTasksEntity

class HomeOpenTripsAdapter(
    private val tripsList: List<Any?>?,
    private val adapterType: AdapterType,
    private val onOpenOrderClick: ((Int) -> Unit)? = null,
    private val onCompleteOrderClick: ((Int) -> Unit)? = null,
    private val onCancelOrderClick: ((Int) -> Unit)? = null
) : RecyclerView.Adapter<HomeOpenTripsAdapter.HomeTripsViewHolder>() {

    enum class AdapterType {
        OPEN_TASKS,
        COMPLETED_TASKS,
        CANCELED_TASKS
    }

    inner class HomeTripsViewHolder(val itemBinding: LayoutHomeTripsBinding) :
        RecyclerView.ViewHolder(itemBinding.root) {
        @SuppressLint("SetTextI18n")
        fun bind(currentItem: Any?) {

            when (adapterType) {
                AdapterType.OPEN_TASKS -> {
                    val openTask = currentItem as? GetTasksEntity.OpenTasks
                    openTask?.let {
                        changeTextColor(this, it.status.toString(),itemBinding)
                        itemBinding.textTripCode.text = itemBinding.root.context.getString(R.string.trip) + " (${it.code})"
                        itemBinding.tripTotalOrders.text = "0"
                        itemBinding.tripTotalPackages.text = "0"
                        itemBinding.tripSlot.text = it.slot
                        itemBinding.tripDate.text = it.date

                        // Setup RecyclerView for orders
                        val ordersAdapter =
                            OpenTasksAdapter(it.orders, object : OpenTasksAdapter.OpenItemClick {
                                override fun onClick(taskId: Int) {
                                    onOpenOrderClick?.invoke(taskId)
                                }
                            })
                        itemBinding.ordersRecyclerView.apply {
                            layoutManager = LinearLayoutManager(context)
                            adapter = ordersAdapter
                        }
                    }
                }

                AdapterType.COMPLETED_TASKS -> {
                    val completedTask = currentItem as? GetTasksEntity.CompletedTasks
                    completedTask?.let {
                        changeTextColor(this, it.status.toString(), itemBinding)
                        itemBinding.textTripCode.text =
                            itemBinding.root.context.getString(R.string.trip) + " (${it.code})"
                        itemBinding.tripTotalOrders.text = "0"
                        itemBinding.tripTotalPackages.text = "0"
                        itemBinding.tripSlot.text = it.slot
                        itemBinding.tripDate.text = it.date
                        val completeAdapter = CompletedTasksAdapter(it.orders,
                            object : CompletedTasksAdapter.CompletedItemClick {
                                override fun onClick(taskId: Int) {
                                    onCompleteOrderClick?.invoke(taskId)
                                }

                            })
                        itemBinding.ordersRecyclerView.apply {
                            layoutManager = LinearLayoutManager(context)
                            adapter = completeAdapter
                        }

                        // Setup RecyclerView for orders (if applicable)
                        // Adjust as per your CompletedTasksAdapter setup
                    }
                }
                AdapterType.CANCELED_TASKS -> {
                    val canceledTask = currentItem as? GetTasksEntity.CanceledTasks
                    canceledTask?.let {
                        changeTextColor(this, it.status.toString(), itemBinding)
                        itemBinding.textTripCode.text =
                            itemBinding.root.context.getString(R.string.trip) + " (${it.code})"
                        itemBinding.tripTotalOrders.text = "0"
                        itemBinding.tripTotalPackages.text = "0"
                        itemBinding.tripSlot.text = it.slot
                        itemBinding.tripDate.text = it.date
                        val cancelAdapter = CanceledTasksAdapter(it.orders,
                            object : CanceledTasksAdapter.CanceledItemClick {
                                override fun onClick(taskId: Int) {
                                    onCancelOrderClick?.invoke(taskId)
                                }

                            })
                        itemBinding.ordersRecyclerView.apply {
                            layoutManager = LinearLayoutManager(context)
                            adapter = cancelAdapter
                        }

                        // Setup RecyclerView for orders (if applicable)
                        // Adjust as per your CompletedTasksAdapter setup
                    }
                }
            }
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeTripsViewHolder {
        val itemBinding =
            LayoutHomeTripsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HomeTripsViewHolder(itemBinding)
    }

    override fun getItemCount(): Int = tripsList?.size ?: 0

    override fun onBindViewHolder(holder: HomeTripsViewHolder, position: Int) {
        val currentTrip = tripsList?.get(position)
        holder.bind(currentTrip)
    }

    private fun changeTextColor(
        holder: HomeTripsViewHolder,
        status: String,
        itemBinding: LayoutHomeTripsBinding,
    ) {
        when (status) {
            SCHEDULED -> {
                itemBinding.textTripStatus.text = holder.itemView.context.getString(R.string.scheduled)
                changeLabelColor(holder, R.color.colorScheduled)
            }

            LOADED -> {
                itemBinding.textTripStatus.text = holder.itemView.context.getString(R.string.loaded)
                changeLabelColor(holder, R.color.orange_color)
            }

//            PARTIAL_PICKED -> {
//                changeLabelColor(holder, R.color.not_delivered_action)
//            }

            IN_TRANSIT -> {
                itemBinding.textTripStatus.text = holder.itemView.context.getString(R.string.in_transit)
                changeLabelColor(holder, R.color.partial_action)
            }

            COMPLETED-> {
                itemBinding.textTripStatus.text = holder.itemView.context.getString(R.string.completed)
                changeLabelColor(holder, R.color.colorAccent)
            }
            DELIVERED -> {
                itemBinding.textTripStatus.text = holder.itemView.context.getString(R.string.delivered)
                changeLabelColor(holder, R.color.colorAccent)
            }
            NOT_DELIVERED -> {
                itemBinding.textTripStatus.text = holder.itemView.context.getString(R.string.not_delivered)
                changeLabelColor(holder, R.color.red)
            }
            CANCELLED -> {
                itemBinding.textTripStatus.text = holder.itemView.context.getString(R.string.canceled)
                changeLabelColor(holder, R.color.red)
            }
            STATUS_PARTIAL_DELIVERED ->{
                itemBinding.textTripStatus.text = holder.itemView.context.getString(R.string.partia_delivered)
                changeLabelColor(holder, R.color.partial_action)
            }
        }
    }

    private fun changeLabelColor(
        holder: HomeOpenTripsAdapter.HomeTripsViewHolder,
        actionColorRes: Int,
    ) {
        val actionDrawable =
            ContextCompat.getDrawable(holder.itemView.context, R.drawable.primary_solid_bg)
        actionDrawable?.let {
            val actionColor = ContextCompat.getColor(holder.itemView.context, actionColorRes)
            val wrappedDrawable = DrawableCompat.wrap(it)
            DrawableCompat.setTint(wrappedDrawable, actionColor)
            holder.itemBinding.textTripStatus.background = wrappedDrawable
        }
        //holder.itemView.setBackgroundColor(holder.itemView.context.getColor(bgColorRes))
    }
}