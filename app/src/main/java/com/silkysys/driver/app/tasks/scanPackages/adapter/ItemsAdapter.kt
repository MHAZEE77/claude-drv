package com.silkysys.driver.app.tasks.scanPackages.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.silkysys.driver.domain.tasks.getOrderDetails.entity.GetOrderDetailsEntity
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R

/**
 *
 * Created by: Mahmoud Ibrahim on 5/19/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ItemsAdapter (private val items :List<GetOrderDetailsEntity.Packages.Items>)
    : RecyclerView.Adapter<ItemsAdapter.ItemsViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemsViewHolder {
        val view= LayoutInflater.from(parent.context).inflate(R.layout.item_in_package,parent,false)
        return ItemsViewHolder(view)
    }
    override fun getItemCount(): Int {
        return items.size
    }
    override fun onBindViewHolder(holder: ItemsViewHolder, position: Int) {
        holder.itemName.text= items[position].name
        holder.itemQuantity.text= items[position].quantity.toString()
    }
    class ItemsViewHolder(itemView: View): ViewHolder(itemView){
        val itemName: TextView = itemView.findViewById(R.id.tvItemName)
        val itemQuantity: TextView = itemView.findViewById(R.id.tvItemQuantity)
    }

}