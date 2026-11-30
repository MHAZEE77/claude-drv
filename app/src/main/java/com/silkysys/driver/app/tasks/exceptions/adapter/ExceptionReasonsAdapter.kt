package com.silkysys.driver.app.tasks.exceptions.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R
import com.silkysys.driver.databinding.SubReasonItemBinding
import com.silkysys.driver.domain.tasks.exceptions.entity.ExceptionReasonsEntity

class ExceptionReasonsAdapter(
    private val exceptionReasons: List<ExceptionReasonsEntity.ExceptionsReasons>,
    private val onReasonSelected: (ExceptionReasonsEntity.ExceptionsReasons) -> Unit
) : RecyclerView.Adapter<ExceptionReasonsAdapter.ExceptionReasonsVH>() {

    var selectedPosition = 0
    inner class ExceptionReasonsVH(val itemBinding: SubReasonItemBinding) :
        ViewHolder(itemBinding.root) {
        @SuppressLint("UseCompatLoadingForDrawables")
        fun bind(currentReason: ExceptionReasonsEntity.ExceptionsReasons, position: Int) {
            itemBinding.tvSubReasonName.text = currentReason.reason
            itemBinding.root.setOnClickListener {
                selectedPosition = position
                notifyDataSetChanged()
                onReasonSelected.invoke(exceptionReasons[position])
            }
            if(selectedPosition == position) {
                itemBinding.ivSelected.visibility = View.VISIBLE
                itemBinding.root.background= itemBinding.root.resources.getDrawable(R.drawable.custom_border)
            }
            else {
                itemBinding.ivSelected.visibility = View.GONE
                itemBinding.root.background= itemBinding.root.resources.getDrawable(R.drawable.items_border)

            }

        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExceptionReasonsVH {
        val itemBinding =
            SubReasonItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ExceptionReasonsVH(itemBinding)
    }

    override fun getItemCount(): Int  = exceptionReasons.size

    override fun onBindViewHolder(holder: ExceptionReasonsVH, position: Int) {
        val currentReason = exceptionReasons[position]
        holder.bind(currentReason,position)
    }
}



