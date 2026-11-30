package com.silkysys.driver.app.authentication.main.dashboard.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.Recycler
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R
import com.silkysys.driver.data.authentication.dashboard.dto.DashboardResponse
import com.silkysys.driver.domain.authentication.dashboard.entity.DashboardEntity


/**
 *
 * Created by: Mahmoud Ibrahim on 10/24/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class TodayTasksAdapter(
    private val tasks: ArrayList<DashboardEntity.Tasks>,
    private val listener: TaskClickListener)
    : RecyclerView.Adapter<TodayTasksAdapter.TodayTaskViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodayTaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.today_task_item,parent,false)
        return TodayTaskViewHolder(view)
    }

    override fun getItemCount(): Int {
        return tasks.size
    }

    override fun onBindViewHolder(holder: TodayTaskViewHolder, position: Int) {
        holder.name.text= tasks[position].fullName
        holder.status.text= tasks[position].status
        holder.cost.text= tasks[position].codeAmount
        holder.address.text= tasks[position].deliveryAddress
        holder.estimatedTime.text= tasks[position].estimateTime
        holder.estimatedDistance.text= tasks[position].estimateDistance
        if (tasks[position].piecesCount >1)
            holder.piecesCount.text= tasks[position].piecesCount.toString()
                .plus(" "+holder.itemView.context.getString(R.string.piecesLabel))
        else
            holder.piecesCount.text= tasks[position].piecesCount.toString()
                .plus(holder.itemView.context.getString(R.string.onePiecesLabel))
        holder.itemView.setOnClickListener {
            listener.onTaskClick(tasks[position])
        }
    }
    interface TaskClickListener{
        fun onTaskClick(task: DashboardEntity.Tasks)
    }
    class TodayTaskViewHolder(itemView: View): ViewHolder(itemView){
        val name: TextView= itemView.findViewById(R.id.tvTaskName)
        val status: TextView= itemView.findViewById(R.id.tvTaskStatus)
        val estimatedTime: TextView= itemView.findViewById(R.id.tvEstimatedTime)
        val estimatedDistance: TextView= itemView.findViewById(R.id.tvEstimatedDistance)
        val address: TextView= itemView.findViewById(R.id.tvTaskAddress)
        val piecesCount: TextView= itemView.findViewById(R.id.tvPiecesCount)
        val cost: TextView= itemView.findViewById(R.id.tvTaskCost)
    }
}