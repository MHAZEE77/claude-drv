package com.silkysys.driver.app.authentication.main.tasks.adapter

import android.annotation.SuppressLint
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
import com.silkysys.driver.app.utility.Constants.CANCELLED
import com.silkysys.driver.app.utility.Constants.COMPLETED
import com.silkysys.driver.domain.tasks.allTasks.entity.GetTasksEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 8/7/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

class CanceledTasksAdapter (private val completedTasks: List<GetTasksEntity.TripOrdersEntity>,
                            private val completedItemClick: CanceledItemClick)
    : RecyclerView.Adapter<CanceledTasksAdapter.CanceledTasksViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CanceledTasksViewHolder {
        val view= LayoutInflater.from(parent.context).inflate(R.layout.task_item,parent, false)
        return CanceledTasksViewHolder(view)
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onBindViewHolder(holder: CanceledTasksViewHolder, position: Int) {
        holder.taskDate.text = completedTasks[position].startDate.plus(",")
        holder.taskTime.text = completedTasks[position].startTime
        holder.taskCustomer.text = completedTasks[position].fullName
        holder.taskAddress.text = completedTasks[position].deliveryAddress
        holder.taskCode.text = completedTasks[position].code
        val piecesLabel: String = if (completedTasks[position].piecesCount!! > 1)
            holder.itemView.context.getString(R.string.piecesLabel)
        else holder.itemView.context.getString(R.string.onePiecesLabel)
        holder.piecesCount.text = completedTasks[position].piecesCount.toString()
            .plus(piecesLabel)
        val actionDrawable = ContextCompat.getDrawable(holder.itemView.context, R.drawable.primary_solid_bg)

        when (completedTasks[position].status) {
            CANCELLED -> {
                holder.taskActionLabel.text= holder.itemView.context.getString(R.string.canceled)
                changeLabelColor(holder, actionDrawable, R.color.cancelled_action, R.color.canceled_bg)
            }
        }
            holder.itemView.setOnClickListener {
                completedItemClick.onClick(completedTasks[position].id!!)
            }
        }
    @RequiresApi(Build.VERSION_CODES.M)
    private fun changeLabelColor(holder: CanceledTasksViewHolder, actionDrawable: Drawable?, actionColorRes: Int, bgColorRes: Int) {
        actionDrawable?.let {
            val actionColor = ContextCompat.getColor(holder.itemView.context, actionColorRes)
            val wrappedDrawable = DrawableCompat.wrap(it)
            DrawableCompat.setTint(wrappedDrawable, actionColor)
            holder.taskActionLabel.background = wrappedDrawable
        }
       // holder.costIcon.setColorFilter(holder.itemView.context.getColor(actionColorRes))
        //holder.taskCost.setTextColor(holder.itemView.context.getColor(actionColorRes))
        //holder.itemView.setBackgroundColor(holder.itemView.context.getColor(bgColorRes))
    }
    override fun getItemCount(): Int {
        return completedTasks.size
    }

    interface CanceledItemClick{
        fun onClick(taskId: Int)
    }
    class CanceledTasksViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val taskDate: TextView = itemView.findViewById(R.id.tvTaskDate)
        val taskTime: TextView = itemView.findViewById(R.id.tvTaskTime)
        val taskActionLabel: TextView = itemView.findViewById(R.id.tvTaskActionLabel)
        val taskCustomer: TextView = itemView.findViewById(R.id.tvTaskCustomer)
        val taskAddress: TextView = itemView.findViewById(R.id.tvTaskAddress)
        val taskCode: TextView = itemView.findViewById(R.id.tvTaskCode)
        val piecesCount: TextView = itemView.findViewById(R.id.tvPiecesCount)
        val taskCost: TextView = itemView.findViewById(R.id.tvTaskCost)
        val costIcon: ImageView = itemView.findViewById(R.id.ivCostIcon)
    }
}