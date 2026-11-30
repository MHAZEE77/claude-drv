package com.silkysys.driver.app.tasks.collectMoney.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.silkysys.driver.data.tasks.collectItems.request.ItemsItem
import com.silkysys.driver.data.tasks.collectItems.request.PackagesItem
import com.silkysys.driver.databinding.FragmentCollectMoneyBinding
import com.silkysys.driver.databinding.ItemPackageBinding
import com.silkysys.driver.domain.tasks.getOrderDetails.entity.GetOrderDetailsEntity

class PackageAdapter(
    private val packages: List<GetOrderDetailsEntity.Packages>,
       val binding: FragmentCollectMoneyBinding
) : RecyclerView.Adapter<PackageAdapter.PackageViewHolder>() {


    inner class PackageViewHolder(val binding: ItemPackageBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(currentPackage: GetOrderDetailsEntity.Packages) {
            binding.apply {
                packageNumber.text = currentPackage.code
                val itemsAdapter = ItemsAdapter(currentPackage.items)
                rvItems.layoutManager =
                    LinearLayoutManager(itemView.context, LinearLayoutManager.VERTICAL, false)
                rvItems.adapter = itemsAdapter
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PackageViewHolder {
        val itemBinding =
            ItemPackageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PackageViewHolder(itemBinding)
    }

    override fun getItemCount(): Int = packages.size

    override fun onBindViewHolder(holder: PackageViewHolder, position: Int) {
        val currentPackage = packages[position]
        holder.bind(currentPackage)
    }



    fun areAllItemsCompleted(): Boolean {
        for (packageIndex in packages.indices) {
            val packageViewHolder =
                binding.rvPackages.findViewHolderForAdapterPosition(packageIndex) as? PackageViewHolder
            packageViewHolder?.let {
                val itemsAdapter = it.binding.rvItems.adapter as? ItemsAdapter
                itemsAdapter?.let {
                    if (!it.isAllFieldsFilled()) {
                        return false
                    }
                }
            }
        }
        return true
    }

    fun areAllQuantitiesValid(): Boolean {
        for (packageIndex in packages.indices) {
            val packageViewHolder =
                binding.rvPackages.findViewHolderForAdapterPosition(packageIndex) as? PackageViewHolder
            packageViewHolder?.let {
                val itemsAdapter = it.binding.rvItems.adapter as? ItemsAdapter
                itemsAdapter?.let {
                    if (!it.areAllQuantitiesValid()) {
                        return false
                    }
                }
            }
        }
        return true
    }

    fun getAllEditTextValues():List<PackagesItem> {
        val allItemsValues = mutableListOf<List<ItemsItem>>()
        val packagesList = mutableListOf<PackagesItem>()

        for (packageIndex in packages.indices) {
            val packageViewHolder =
                binding.rvPackages.findViewHolderForAdapterPosition(packageIndex) as? PackageViewHolder
            packageViewHolder?.let {
                val itemsAdapter = it.binding.rvItems.adapter as? ItemsAdapter
                packagesList.add(PackagesItem(code = packages[packageIndex].code, items = itemsAdapter?.getAllCollectMoneyObjects()))
                itemsAdapter?.let {
                    allItemsValues.add(it.getAllCollectMoneyObjects())

                }

            }
        }
        return packagesList
    }


}







