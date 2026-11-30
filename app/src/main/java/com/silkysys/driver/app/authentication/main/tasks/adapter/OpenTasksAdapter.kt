package com.silkysys.driver.app.authentication.main.tasks.adapter

import android.annotation.SuppressLint
import android.graphics.PorterDuff
import android.graphics.drawable.Drawable
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.recyclerview.widget.RecyclerView
import com.silkysys.driver.R
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.utility.Constants.ARRIVED
import com.silkysys.driver.app.utility.Constants.ASSIGNED
import com.silkysys.driver.app.utility.Constants.CANCELLED
import com.silkysys.driver.app.utility.Constants.DELIVERED
import com.silkysys.driver.app.utility.Constants.IN_TRANSIT
import com.silkysys.driver.app.utility.Constants.LOADED
import com.silkysys.driver.app.utility.Constants.NOT_DELIVERED
import com.silkysys.driver.app.utility.Constants.PARTIAL_LOADED
import com.silkysys.driver.domain.tasks.allTasks.entity.GetTasksEntity


/**
 *
 * Created by: Mahmoud Ibrahim on 8/7/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

class OpenTasksAdapter (private val openTasksList: List<GetTasksEntity.TripOrdersEntity>, private val openItemClick: OpenItemClick)
    : RecyclerView.Adapter<OpenTasksAdapter.OpenTasksViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OpenTasksViewHolder {
        val view= LayoutInflater.from(parent.context).inflate(R.layout.task_item,parent, false)
        return OpenTasksViewHolder(view)
    }

    @RequiresApi(Build.VERSION_CODES.M)
    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onBindViewHolder(holder: OpenTasksViewHolder, position: Int) {
        holder.taskDate.text = openTasksList[position].startDate.plus(",")
        holder.taskTime.text = openTasksList[position].startTime
        holder.taskCustomer.text = openTasksList[position].fullName
        holder.taskAddress.text = openTasksList[position].deliveryAddress
        holder.taskCode.text = openTasksList[position].code
        holder.taskCost.text= openTasksList[position].codAmount
        val piecesLabel: String= if(openTasksList[position].piecesCount!!>1)
            holder.itemView.context.getString(R.string.piecesLabel)
        else holder.itemView.context.getString(R.string.onePiecesLabel)
        holder.piecesCount.text = openTasksList[position].piecesCount.toString()
            .plus(piecesLabel)

        val actionDrawable = ContextCompat.getDrawable(holder.itemView.context, R.drawable.primary_solid_bg)

        when(openTasksList[position].status){
            LOADED ->{
                holder.taskActionLabel.text= holder.itemView.context.getString(R.string.loaded)
                changeLabelColor(holder, actionDrawable, R.color.picked_action, R.color.picked_bg)
            }
            PARTIAL_LOADED -> {
                holder.taskActionLabel.text= holder.itemView.context.getString(R.string.partial_loaded)
                changeLabelColor(holder, actionDrawable, R.color.partial_action, R.color.partial_completed_bg)
            }
            ASSIGNED -> {
                holder.taskActionLabel.text= holder.itemView.context.getString(R.string.status_assigned)
                changeLabelColor(holder, actionDrawable, R.color.assigned_action, R.color.assigned_bg)
            }
            ARRIVED -> {
                holder.taskActionLabel.text= holder.itemView.context.getString(R.string.arrived)
                changeLabelColor(holder, actionDrawable, R.color.arrived_action, R.color.arrived_bg)
            }
            NOT_DELIVERED -> {
                holder.taskActionLabel.text= holder.itemView.context.getString(R.string.not_delivered)
                changeLabelColor(holder, actionDrawable, R.color.not_delivered_action, R.color.notDelivered_bg)
            }
            DELIVERED -> {
                holder.taskActionLabel.text= holder.itemView.context.getString(R.string.delivered)
                changeLabelColor(holder, actionDrawable, R.color.colorAccent, R.color.colorWhite)
            }
            IN_TRANSIT -> {
                holder.taskActionLabel.text= holder.itemView.context.getString(R.string.in_transit)
                changeLabelColor(holder, actionDrawable, R.color.partial_action, R.color.colorWhite)
            }
            CANCELLED -> {
                holder.taskActionLabel.text= holder.itemView.context.getString(R.string.canceled)
                changeLabelColor(holder, actionDrawable, R.color.cancelled_action, R.color.canceled_bg)
            }
        }
        holder.itemView.setOnClickListener {
            openItemClick.onClick(openTasksList[position].id)
        }
    }
    @RequiresApi(Build.VERSION_CODES.M)
    private fun changeLabelColor(holder: OpenTasksViewHolder, actionDrawable: Drawable?, actionColorRes: Int, bgColorRes: Int) {
        actionDrawable?.let {
            val actionColor = ContextCompat.getColor(holder.itemView.context, actionColorRes)
            val wrappedDrawable = DrawableCompat.wrap(it)
            DrawableCompat.setTint(wrappedDrawable, actionColor)
            holder.taskActionLabel.background = wrappedDrawable
        }
    }
    override fun getItemCount(): Int {
        return openTasksList.size
    }

    interface OpenItemClick{
        fun onClick(taskId: Int)
    }

    class OpenTasksViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val taskDate: TextView = itemView.findViewById(R.id.tvTaskDate)
        val taskTime: TextView = itemView.findViewById(R.id.tvTaskTime)
        val taskActionLabel: TextView = itemView.findViewById(R.id.tvTaskActionLabel)
        val taskCustomer: TextView = itemView.findViewById(R.id.tvTaskCustomer)
        val taskAddress: TextView = itemView.findViewById(R.id.tvTaskAddress)
        val taskCode: TextView = itemView.findViewById(R.id.tvTaskCode)
        val piecesCount: TextView = itemView.findViewById(R.id.tvPiecesCount)
        val costIcon: ImageView = itemView.findViewById(R.id.ivCostIcon)
        val taskCost: TextView = itemView.findViewById(R.id.tvTaskCost)
    }
}