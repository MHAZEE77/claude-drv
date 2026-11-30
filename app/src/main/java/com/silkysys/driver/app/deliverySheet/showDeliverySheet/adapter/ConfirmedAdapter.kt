package com.silkysys.driver.app.deliverySheet.showDeliverySheet.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.Recycler
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R
import com.silkysys.driver.domain.deliverySheet.showDeliverySheet.entity.ShowDeliverySheetEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 7/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ConfirmedAdapter(
    private val onClickListener: OnClickListener,
    private val confirmedList: List<ShowDeliverySheetEntity.Confirmed>)
    :RecyclerView.Adapter<ConfirmedAdapter.ConfirmedViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConfirmedViewHolder {
       val view= LayoutInflater.from(parent.context).inflate(R.layout.delivery_item,parent,false)
        return ConfirmedViewHolder(view)
    }
    override fun getItemCount(): Int {
        return confirmedList.size
    }
    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onBindViewHolder(holder: ConfirmedViewHolder, position: Int) {
        val piecesLabel= holder.itemView.context.getString(R.string.piecesLabel)
        val onePiecesLabel= holder.itemView.context.getString(R.string.onePiecesLabel)
        if (confirmedList[position].pieces.toInt()>1)
            holder.confirmedPieces.text= confirmedList[position].pieces.plus(piecesLabel)
        else
            holder.confirmedPieces.text= confirmedList[position].pieces.plus(onePiecesLabel)
        holder.confirmedName.text= confirmedList[position].code
        holder.confirmedDate.text= confirmedList[position].created_at
        holder.confirmedStatus.text= holder.itemView.context.getString(R.string.status_confirmed)
        holder.confirmedStatus.background= holder.itemView.context.getDrawable(R.drawable.confirmed_status_bg)
        holder.itemView.setOnClickListener {
            onClickListener.onClick(confirmedList[position])
        }
    }
    class ConfirmedViewHolder(itemView: View): ViewHolder(itemView){
        val confirmedName: TextView = itemView.findViewById(R.id.tv_deliveryName)
        val confirmedPieces: TextView = itemView.findViewById(R.id.tv_deliveryPieces)
        val confirmedDate: TextView = itemView.findViewById(R.id.tv_deliveryDate)
        val confirmedStatus: TextView = itemView.findViewById(R.id.tv_deliveryStatus)
    }
    interface OnClickListener{
        fun onClick(showSheetEntity: ShowDeliverySheetEntity.Confirmed)
    }
}