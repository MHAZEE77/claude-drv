package com.silkysys.driver.app.tasks.map.adapter

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R
import com.silkysys.driver.domain.tasks.nearestTasks.entity.NearestTasksEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 9/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class TripsAdapter(private val nearestTasks: ArrayList<NearestTasksEntity.Trips>,
                 private val orderClickListener: OrdersAdapter.OrderClickInterface
) : RecyclerView.Adapter<TripsAdapter.NearestViewHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NearestViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.nearest_task_item,parent,false)
        return NearestViewHolder(view)
    }

    override fun getItemCount(): Int {
        return nearestTasks.size
    }

    @SuppressLint("UseCompatLoadingForDrawables", "SetTextI18n")
     override fun onBindViewHolder(holder: NearestViewHolder, position: Int) {
        holder.tripCode.text = "(${nearestTasks[position].code})"
        holder.orderCount.text = nearestTasks[position].totalOrders.toString()
        holder.date.text = nearestTasks[position].departureTime?.split(" (", ")")?.get(0) ?: ""
        holder.slot.text = nearestTasks[position].departureTime?.split(" (", ")")?.get(1) ?: ""
        holder.ordersView.adapter = OrdersAdapter(nearestTasks[position].orders,orderClickListener)
        holder.ordersView.layoutManager = LinearLayoutManager(holder.itemView.context)
    }
    class NearestViewHolder(itemView: View): ViewHolder(itemView){
        val tripCode: TextView= itemView.findViewById(R.id.tvTripCode)
        val orderCount: TextView= itemView.findViewById(R.id.tvOrdersCount)
        val date: TextView= itemView.findViewById(R.id.tvDate)
        val slot: TextView= itemView.findViewById(R.id.tvSlot)
         val ordersView: RecyclerView= itemView.findViewById(R.id.rvOrders)
    }

}