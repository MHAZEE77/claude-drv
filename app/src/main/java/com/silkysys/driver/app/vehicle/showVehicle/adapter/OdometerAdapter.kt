package com.silkysys.driver.app.vehicle.showVehicle.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R
import com.silkysys.driver.domain.vehicle.showVehicle.entity.ShowVehicleEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 7/6/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class OdometerAdapter(private val odometers: List<ShowVehicleEntity.Meters>)
    :RecyclerView.Adapter<OdometerAdapter.OdometerViewHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OdometerViewHolder {
        val view= LayoutInflater.from(parent.context).inflate(R.layout.odometer_item,parent,false)
        return OdometerViewHolder(view)
    }

    override fun getItemCount(): Int {
        return odometers.size
    }

    override fun onBindViewHolder(holder: OdometerViewHolder, position: Int) {
        holder.odometerValue.text= odometers[position].value.toString()
        holder.odometerUserName.text= odometers[position].createdBy
        holder.odometerLatest.text= odometers[position].meterRecorded

    }
    class OdometerViewHolder(itemView: View):ViewHolder(itemView) {
        val odometerValue: TextView = itemView.findViewById(R.id.tv_odometerItemValue)
        val odometerLatest: TextView = itemView.findViewById(R.id.tv_itemLatestReading)
        val odometerUserName: TextView = itemView.findViewById(R.id.tv_itemUserName)
    }

}