package com.silkysys.driver.app.tasks.completeTask.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R
import com.silkysys.driver.domain.tasks.completeOptions.entity.CompleteOptionsEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 9/4/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class RemarkValuesAdapter(private val fields: ArrayList<CompleteOptionsEntity.CompleteOption.Fields>,
                          private val onClickListener: OnClickListener  )
    : RecyclerView.Adapter<RemarkValuesAdapter.RemarkViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RemarkViewHolder {
        val view= LayoutInflater.from(parent.context).inflate(R.layout.remark_item,parent,false)
        return RemarkViewHolder(view)
    }

    override fun getItemCount(): Int {
        return fields.size
    }

    override fun onBindViewHolder(holder: RemarkViewHolder, position: Int) {
        when(fields[position].type){
            "date" -> {
                holder.remarkTitle.text= fields[position].name
                holder.fieldEditText.isEnabled= false
                holder.fieldIcon.visibility= View.VISIBLE
                holder.fieldIcon.setOnClickListener {
                    onClickListener.setRemarkDate(holder.fieldEditText)
                }
            }
            else -> {
                    holder.remarkTitle.text= fields[position].name
                    holder.fieldEditText.isEnabled= true
                    holder.fieldIcon.visibility= View.GONE
                }
        }
    }
    interface OnClickListener{
        fun setRemarkDate(editText: EditText)
    }
    class RemarkViewHolder(itemView: View): ViewHolder(itemView){
        val remarkTitle: TextView= itemView.findViewById(R.id.tv_remarkTitle)
        val fieldEditText: EditText= itemView.findViewById(R.id.et_remarkValue)
        val fieldIcon: ImageView= itemView.findViewById(R.id.iv_remarkCalendar)
    }
}