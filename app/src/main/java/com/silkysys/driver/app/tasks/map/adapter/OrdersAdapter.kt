package com.silkysys.driver.app.tasks.map.adapter

import android.graphics.drawable.Drawable
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import androidx.recyclerview.widget.RecyclerView
import com.silkysys.driver.R
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.utility.Constants.ARRIVED
import com.silkysys.driver.app.utility.Constants.ASSIGNED
import com.silkysys.driver.app.utility.Constants.CANCELLED
import com.silkysys.driver.app.utility.Constants.COMPLETED
import com.silkysys.driver.app.utility.Constants.LOADED
import com.silkysys.driver.app.utility.Constants.NOT_DELIVERED
import com.silkysys.driver.app.utility.Constants.PARTIAL_LOADED
import com.silkysys.driver.app.utility.Constants.STATUS_PARTIAL_DELIVERED
import com.silkysys.driver.domain.tasks.nearestTasks.entity.NearestTasksEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 5/8/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class OrdersAdapter(private val orders: List<NearestTasksEntity.Trips.Orders>,
                    private val orderClick: OrderClickInterface )
    : RecyclerView.Adapter<OrdersAdapter.OrderViewHolder>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view= LayoutInflater.from(parent.context).inflate(R.layout.order_item,parent,false)
        return OrderViewHolder(view)
    }

    override fun getItemCount(): Int {
         return orders.size
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.orderName.text= orders[position].code
        holder.orderCost.text= orders[position].codAmount
        if (orders[position].quantity > 1) {
            holder.orderPiecesCount.text=
                orders[position].quantity.toString().plus(holder.itemView.context.getString(R.string.packages))
            }else{
            holder.orderPiecesCount.text =
                orders[position].quantity.toString().plus(holder.itemView.context.getString(R.string.package_label))
        }
        holder.orderTime.text= orders[position].estmiatedDeliveryTime
        holder.orderDistance.text= orders[position].estimatedDeliveryDistance
        holder.orderAddress.text= orders[position].deliveryAddress
        holder.orderStatus.text= orders[position].status
        val actionDrawable = ContextCompat.getDrawable(holder.itemView.context, R.drawable.primary_solid_bg)
        when(orders[position].status){
            LOADED ->{
                changeLabelColor(holder, actionDrawable, R.color.picked_action, R.color.picked_bg)
            }
            PARTIAL_LOADED -> {
                changeLabelColor(holder, actionDrawable, R.color.partial_action, R.color.partial_completed_bg)
            }
            ASSIGNED -> {
                changeLabelColor(holder, actionDrawable, R.color.assigned_action, R.color.assigned_bg)
            }
//            "started" -> {
//                changeLabelColor(holder, actionDrawable, R.color.colorPrimary, R.color.started_bg)
//            }
            ARRIVED -> {
                changeLabelColor(holder, actionDrawable, R.color.arrived_action, R.color.arrived_bg)
            }
            NOT_DELIVERED -> {
                changeLabelColor(holder, actionDrawable, R.color.not_delivered_action, R.color.notDelivered_bg)
            }
            CANCELLED -> {
                changeLabelColor(holder, actionDrawable, R.color.cancelled_action, R.color.canceled_bg)
            }
            STATUS_PARTIAL_DELIVERED -> {
                changeLabelColor(holder, actionDrawable, R.color.partial_action, R.color.partial_completed_bg)
            }
            COMPLETED -> {
                changeLabelColor(holder, actionDrawable, R.color.colorAccent, R.color.started_bg)
            }
        }
        holder.itemView.setOnClickListener {
            orderClick.orderClick(orders[position])
        }
    }
    @RequiresApi(Build.VERSION_CODES.M)
    private fun changeLabelColor(holder: OrderViewHolder, actionDrawable: Drawable?, actionColorRes: Int, bgColorRes: Int) {
        actionDrawable?.let {
            val actionColor = ContextCompat.getColor(holder.itemView.context, actionColorRes)
            val wrappedDrawable = DrawableCompat.wrap(it)
            DrawableCompat.setTint(wrappedDrawable, actionColor)
            holder.orderStatus.background = wrappedDrawable
        }
    }
    interface OrderClickInterface{
        fun orderClick(order: NearestTasksEntity.Trips.Orders)
    }
    class OrderViewHolder(itemView: View): ViewHolder(itemView){
        val orderName: TextView = itemView.findViewById(R.id.tvOrderName)
        val orderCost: TextView = itemView.findViewById(R.id.tvOrderCost)
        val orderPiecesCount: TextView = itemView.findViewById(R.id.tvOrederPiecesCount)
        val orderTime: TextView = itemView.findViewById(R.id.tvOrderEstimatedTime)
        val orderDistance: TextView = itemView.findViewById(R.id.tvOrderEstimatedDistance)
        val orderAddress: TextView = itemView.findViewById(R.id.tvOrderAddress)
        val orderStatus: TextView = itemView.findViewById(R.id.tvOrderStatus)
    }
}