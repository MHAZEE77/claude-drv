package com.silkysys.driver.app.reportIssue.reportsHistory.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R

import androidx.recyclerview.widget.RecyclerView
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.domain.reportIssue.reportsHistory.entity.ReportsHistoryEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 6/15/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ResolvedIssuesAdapter(private val reports: ArrayList<ReportsHistoryEntity.Resolved>,
                            private val onClickListener: OnClickListener)
    : RecyclerView.Adapter<ResolvedIssuesAdapter.ReportViewHolder>() {

     override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view=LayoutInflater.from(parent.context).inflate(R.layout.report_item,parent,false)
        return ReportViewHolder(view)
     }
     override fun getItemCount(): Int {
         return reports.size
     }

     override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        holder.reportName.text= reports[position].description
        holder.reportDate.text= Constants.dateTimeConverter(reports[position]
            .created_at)
        holder.itemView.setOnClickListener {
            onClickListener.onClick(reports[position])
        }
     }
    interface OnClickListener{
        fun onClick(report: ReportsHistoryEntity.Resolved)
    }
     class ReportViewHolder(itemView: View): ViewHolder(itemView){
         val reportName: TextView= itemView.findViewById(R.id.tv_reportName)
         val reportDate: TextView= itemView.findViewById(R.id.tv_reportdate)
     }
 }