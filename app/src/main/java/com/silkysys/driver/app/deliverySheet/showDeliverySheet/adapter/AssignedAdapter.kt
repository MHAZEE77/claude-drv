package com.silkysys.driver.app.deliverySheet.showDeliverySheet.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R
import com.silkysys.driver.domain.deliverySheet.showDeliverySheet.entity.ShowDeliverySheetEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 7/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class AssignedAdapter(private val onClickListener: OnClickListener,
    private val assignedList: List<ShowDeliverySheetEntity.Assigned>)
    : RecyclerView.Adapter<AssignedAdapter.AssignedViewHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AssignedViewHolder {
        val view= LayoutInflater.from(parent.context).inflate(R.layout.delivery_item,parent,false)
        return AssignedViewHolder(view)
    }

    override fun getItemCount(): Int {
        return assignedList.size
    }

    @SuppressLint("UseCompatLoadingForDrawables", "SetTextI18n")
    override fun onBindViewHolder(holder: AssignedViewHolder, position: Int) {
        val piecesLabel= holder.itemView.context.getString(R.string.piecesLabel)
        val onePiecesLabel= holder.itemView.context.getString(R.string.onePiecesLabel)
        if (assignedList[position].pieces.toInt()>1)
            holder.assignedPieces.text= assignedList[position].pieces.plus(piecesLabel)
        else
            holder.assignedPieces.text= assignedList[position].pieces.plus(onePiecesLabel)
        holder.assignedName.text= assignedList[position].code
        holder.assignedDate.text= assignedList[position].created_at
        holder.assignedStatus.text= holder.itemView.context.getString(R.string.status_assigned)
        holder.assignedStatus.background= holder.itemView.context.getDrawable(R.drawable.assigned_status_bg)
        holder.itemView.setOnClickListener {
            onClickListener.onClick(assignedList[position])
        }
    }
    interface OnClickListener{
        fun onClick(showSheetEntity: ShowDeliverySheetEntity.Assigned)
    }
    class AssignedViewHolder(itemView: View): ViewHolder(itemView){
        val assignedName: TextView = itemView.findViewById(R.id.tv_deliveryName)
        val assignedPieces: TextView = itemView.findViewById(R.id.tv_deliveryPieces)
        val assignedDate: TextView = itemView.findViewById(R.id.tv_deliveryDate)
        val assignedStatus: TextView = itemView.findViewById(R.id.tv_deliveryStatus)
    }
}