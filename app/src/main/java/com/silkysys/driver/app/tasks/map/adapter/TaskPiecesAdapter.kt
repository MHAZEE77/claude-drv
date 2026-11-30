package com.silkysys.driver.app.tasks.map.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R

/**
 *
 * Created by: Mahmoud Ibrahim on 9/17/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class TaskPiecesAdapter(private val pieces: ArrayList<String>?):
    RecyclerView.Adapter<TaskPiecesAdapter.TaskViewHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view= LayoutInflater.from(parent.context).inflate(R.layout.piece_item,parent,false)
        return TaskViewHolder(view)
    }

    override fun getItemCount(): Int {
       return pieces!!.size
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.pieceCode.text= pieces!![position]
    }
    class TaskViewHolder(itemView: View): ViewHolder(itemView){
        val pieceCode= itemView.findViewById<TextView>(R.id.tv_pieceItem)
    }
}