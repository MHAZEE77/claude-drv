package com.silkysys.driver.app.tasks.taskDetails.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R
import com.silkysys.driver.domain.tasks.cancelSubReasons.entity.CancelSubReasonsEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 8/15/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class SubReasonsAdapter(private val subReasons: List<CancelSubReasonsEntity.Reasons>,
                        private val subReasonClickListener: ReasonClick) :  RecyclerView.Adapter<SubReasonsAdapter.SubReasonsViewHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubReasonsViewHolder {
        val view= LayoutInflater.from(parent.context).inflate(R.layout.sub_reason_item,parent,false)
        return SubReasonsViewHolder(view)
    }

    override fun getItemCount(): Int {
        return subReasons.size
    }
    var selectedPosition = -1
    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onBindViewHolder(holder: SubReasonsViewHolder, position: Int) {
        holder.subReasonName.text= subReasons[position].name
        holder.itemView.setOnClickListener {
//        change background of selected item
            selectedPosition = position
            notifyDataSetChanged()
            subReasonClickListener.subReasonOnClick(
                subReasons[position])
        }
        if(selectedPosition == position) {
            holder.selectedIcon.visibility = View.VISIBLE
            holder.itemView.background= holder.itemView.resources.getDrawable(R.drawable.custom_border)
        }
        else {
            holder.selectedIcon.visibility = View.GONE
            holder.itemView.background= holder.itemView.resources.getDrawable(R.drawable.items_border)

        }
    }
    class SubReasonsViewHolder(itemView: View): ViewHolder(itemView){
        val subReasonName: TextView = itemView.findViewById(R.id.tv_subReasonName)
        val selectedIcon: ImageView = itemView.findViewById(R.id.iv_selected)
    }
    interface ReasonClick{
        fun subReasonOnClick(subReason: CancelSubReasonsEntity.Reasons)
    }
}