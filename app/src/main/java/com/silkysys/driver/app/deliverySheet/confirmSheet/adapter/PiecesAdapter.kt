package com.silkysys.driver.app.deliverySheet.confirmSheet.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R
import com.silkysys.driver.domain.deliverySheet.showOneSheet.entity.ShowSheetEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 7/25/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class PiecesAdapter(private val sheetPieces: List<ShowSheetEntity.SheetPieces>) : RecyclerView.Adapter<PiecesAdapter.PiecesViewHolder>(){

    class PiecesViewHolder(itemView: View): ViewHolder(itemView){
        val pieceCode: TextView= itemView.findViewById(R.id.tv_pieceItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PiecesViewHolder {
        val view= LayoutInflater.from(parent.context).inflate(R.layout.piece_item,parent,false)
        return PiecesViewHolder(view)
    }

    override fun getItemCount(): Int {
    return sheetPieces.size
    }

    override fun onBindViewHolder(holder: PiecesViewHolder, position: Int) {
           holder.pieceCode.text= sheetPieces[position].code
    }
}