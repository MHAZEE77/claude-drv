package com.silkysys.driver.app.reportIssue.reportTypes.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.bumptech.glide.Glide
import com.silkysys.driver.R
import com.silkysys.driver.domain.reportIssue.reportTypes.entity.ReportTypesEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 6/18/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class TypesAdapter(private val types: ArrayList<ReportTypesEntity.ReportTypes>,
                   private val onTypeClick: ClickOnType
) : RecyclerView.Adapter<TypesAdapter.TypesViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TypesViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.report_type_item,parent,false)
        return TypesViewHolder(parent.context,view)
    }
    class TypesViewHolder(val context: Context ,itemView: View): ViewHolder(itemView){
        val typeName= itemView.findViewById<TextView>(R.id.tv_typeName)
        val typeIcon= itemView.findViewById<ImageView>(R.id.iv_typeIcon)
    }
    override fun onBindViewHolder(holder: TypesViewHolder, position: Int) {
        holder.typeName.text= types[position].name
        Glide.with(holder.context)
            .load(types[position].image)
            .centerInside()
            .placeholder(R.drawable.loading_ic)
            .error(R.drawable.loading_ic)
            .into(holder.typeIcon)

        holder.itemView.setOnClickListener {
            onTypeClick.onTypeClick(types[position])
        }
    }

    override fun getItemCount(): Int {
        return types.size
    }
    interface ClickOnType{
        fun onTypeClick(type: ReportTypesEntity.ReportTypes)
    }
}