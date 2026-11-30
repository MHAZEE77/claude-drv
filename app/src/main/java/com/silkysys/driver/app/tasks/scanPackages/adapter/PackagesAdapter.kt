package com.silkysys.driver.app.tasks.scanPackages.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R
import com.silkysys.driver.domain.tasks.getOrderDetails.entity.GetOrderDetailsEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 5/14/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class PackagesAdapter(
    private val packages: List<GetOrderDetailsEntity.Packages>,
    private val pickedCodes: (String)-> Unit,
    private val onLoadButtonClick: (String?) -> Unit
    )
    : RecyclerView.Adapter<PackagesAdapter.PackageViewHolder>()
{

    @SuppressLint("SuspiciousIndentation")
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PackageViewHolder {
    val view= LayoutInflater.from(parent.context).inflate(R.layout.package_item,parent,false)
        return PackageViewHolder(view)
    }

    override fun getItemCount(): Int {
        return packages.size
    }
    override fun onBindViewHolder(holder: PackageViewHolder, position: Int) {
        holder.packageCode.text= packages[position].code
        if (packages[position].isLoaded=="loaded"){
            pickedCodes.invoke(packages[position].code)
            holder.pickedStatus.visibility= View.VISIBLE
        }else{
            holder.pickedStatus.visibility= View.INVISIBLE
        }
        if (packages[position].items.isNotEmpty()) {
            holder.items.adapter = ItemsAdapter(packages[position].items)
            holder.items.layoutManager = LinearLayoutManager(holder.itemView.context)
        }else{
            holder.itemsLayout.visibility= View.GONE
        }
        holder.packageCode.setOnClickListener {
            onLoadButtonClick.invoke(packages[position].code)
        }
    }
    class PackageViewHolder(itemView: View): ViewHolder(itemView) {
        val packageCode: TextView = itemView.findViewById(R.id.tvPackageCode)
        val pickedStatus: TextView = itemView.findViewById(R.id.tvPickedStatus)
        val items: RecyclerView=  itemView.findViewById(R.id.rvItems)
        val itemsLayout: LinearLayout=  itemView.findViewById(R.id.linItemsView)
    }

}