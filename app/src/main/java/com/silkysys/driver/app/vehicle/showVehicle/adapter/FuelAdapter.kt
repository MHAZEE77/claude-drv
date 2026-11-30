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
 * Created by: Mahmoud Ibrahim on 1/22/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class FuelAdapter (private val fuelList: List<ShowVehicleEntity.Fuels>)
    :RecyclerView.Adapter<FuelAdapter.FuelViewHolder>() {

    class FuelViewHolder(itemView: View): ViewHolder(itemView){
        val fuelValue: TextView= itemView.findViewById(R.id.tvFuelValue)
        val fuelDriverCreator: TextView= itemView.findViewById(R.id.tvDriverName)
        val fuelDate: TextView= itemView.findViewById(R.id.tvFuelDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FuelViewHolder {
        val view= LayoutInflater.from(parent.context).inflate(R.layout.fuel_item,parent,false)
        return FuelViewHolder(view)
    }

    override fun getItemCount(): Int {
        return fuelList.size
    }

    override fun onBindViewHolder(holder: FuelViewHolder, position: Int) {
        holder.fuelValue.text= fuelList[position].addedFuel
        holder.fuelDriverCreator.text= fuelList[position].createdBy
        holder.fuelDate.text= fuelList[position].timeAgo
    }
}