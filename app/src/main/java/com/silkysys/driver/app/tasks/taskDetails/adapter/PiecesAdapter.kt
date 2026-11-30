package com.silkysys.driver.app.tasks.taskDetails.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.Recycler
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R

/**
 *
 * Created by: Mahmoud Ibrahim on 8/13/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class PiecesAdapter(private val pieces: ArrayList<String>): RecyclerView.Adapter<PiecesAdapter.PiecesViewHolder>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PiecesViewHolder {
        val view= LayoutInflater.from(parent.context).inflate(R.layout.piece_item,parent,false)
        return PiecesViewHolder(view)
    }
    override fun getItemCount(): Int {
        return pieces.size
    }

    override fun onBindViewHolder(holder: PiecesViewHolder, position: Int) {
        holder.pieceCode.text= pieces[position]
    }
    class PiecesViewHolder(itemView: View):ViewHolder(itemView){
        val pieceCode: TextView= itemView.findViewById(R.id.tv_pieceItem)
    }

}