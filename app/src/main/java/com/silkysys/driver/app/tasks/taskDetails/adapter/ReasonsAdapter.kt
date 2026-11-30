package com.silkysys.driver.app.tasks.taskDetails.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.Recycler
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R
import com.silkysys.driver.domain.tasks.cancelReasons.entity.CancelReasonsEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 8/15/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ReasonsAdapter(private val reasons: List<CancelReasonsEntity.Reasons>,
            private val reasonClickListener: ReasonClick) :  RecyclerView.Adapter<ReasonsAdapter.ReasonsViewHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReasonsViewHolder {
        val view= LayoutInflater.from(parent.context).inflate(R.layout.reason_item,parent,false)
        return ReasonsViewHolder(view)
    }

    override fun getItemCount(): Int {
        return reasons.size
    }

    override fun onBindViewHolder(holder: ReasonsViewHolder, position: Int) {
        holder.reasonName.text= reasons[position].description
        holder.itemView.setOnClickListener {
            reasonClickListener.reasonOnClick(reasons[position].id)
        }
    }
    class ReasonsViewHolder(itemView: View): ViewHolder(itemView){
        val reasonName: TextView = itemView.findViewById(R.id.tv_reasonName)
    }
    interface ReasonClick{
        fun reasonOnClick(reasonId: Int)
    }
}