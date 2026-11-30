package com.silkysys.driver.app.deliverySheet.showDeliverySheet.adapter

import android.annotation.SuppressLint
 import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView.OnItemClickListener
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
class  PendingAdapter(private val pendingList: List<ShowDeliverySheetEntity.Pending>,
                    private val onItemClickListener: OnClickListener)
    : RecyclerView.Adapter<PendingAdapter.PendingViewHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PendingViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.delivery_item,parent,false)
        return PendingViewHolder(view)
    }

    override fun getItemCount(): Int {
        return pendingList.size
    }
    @SuppressLint("SetTextI18n", "UseCompatLoadingForDrawables")
    override fun onBindViewHolder(holder: PendingViewHolder, position: Int){
        val piecesLabel= holder.itemView.context.getString(R.string.piecesLabel)
        val onePiecesLabel= holder.itemView.context.getString(R.string.onePiecesLabel)
        if (pendingList[position].pieces.toInt()>1)
            holder.pendingPieces.text= pendingList[position].pieces.plus(piecesLabel)
        else
            holder.pendingPieces.text= pendingList[position].pieces.plus(onePiecesLabel)

        holder.pendingName.text= pendingList[position].code
        holder.pendingDate.text= pendingList[position].created_at
         holder.pendingStatus.background= holder.itemView.context.getDrawable(R.drawable.pending_status_bg)
        holder.itemView.setOnClickListener {
            onItemClickListener.onClick(pendingList[position])
        }
    }
    interface OnClickListener{
        fun onClick(pending: ShowDeliverySheetEntity.Pending)
    }
    class PendingViewHolder(itemView: View): ViewHolder(itemView){
        val pendingName: TextView = itemView.findViewById(R.id.tv_deliveryName)
        val pendingPieces: TextView = itemView.findViewById(R.id.tv_deliveryPieces)
        val pendingDate: TextView = itemView.findViewById(R.id.tv_deliveryDate)
        val pendingStatus: TextView = itemView.findViewById(R.id.tv_deliveryStatus)
     }
}