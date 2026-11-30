package com.silkysys.driver.app.tasks.collectMoney.adapter

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.silkysys.driver.data.tasks.collectItems.request.ItemsItem
import com.silkysys.driver.databinding.ItemInsidePackageBinding
import com.silkysys.driver.domain.tasks.getOrderDetails.entity.GetOrderDetailsEntity


class ItemsAdapter(
    private val items: List<GetOrderDetailsEntity.Packages.Items>,
) : RecyclerView.Adapter<ItemsAdapter.ItemsViewHolder>() {

    private val enteredValuesMap = mutableMapOf<Int, ItemsItem>()

    inner class ItemsViewHolder(private val binding: ItemInsidePackageBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: GetOrderDetailsEntity.Packages.Items, position: Int) {
            binding.apply {
                itemName.text = item.name
                itemQuantity.text = "${item.quantity}"
                itemDelivered.setText(
                    enteredValuesMap[position]?.deliveredQuantity ?: ""
                ) // Set entered value if available

                itemDelivered.addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(
                        s: CharSequence?,
                        start: Int,
                        count: Int,
                        after: Int
                    ) {
                    }

                    override fun onTextChanged(
                        s: CharSequence?,
                        start: Int,
                        before: Int,
                        count: Int
                    ) {
                    }

                    // i need to check that enter value is always less or equal to quantity
                    override fun afterTextChanged(s: Editable?) {
                        s?.toString()?.let { text ->
                            if (text.isNotBlank()) {
                                val enteredQuantity = text.toIntOrNull() ?: 0
                                val maxQuantity = item.quantity
                                if (enteredQuantity > maxQuantity) {
                                    // If entered value exceeds quantity, set it to the maximum quantity
                                    itemDelivered.setText(maxQuantity.toString())
                                    //itemDelivered.setSelection(maxQuantity.toString().length) // Move cursor to the end
                                } else {
                                    enteredValuesMap[position] = ItemsItem(
                                        itemName = item.name,
                                        quantity = item.quantity.toString(),
                                        deliveredQuantity =text
                                    )

                                }
                            }
                        }
                    }
                })
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemsViewHolder {
        val itemBinding =
            ItemInsidePackageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ItemsViewHolder(itemBinding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ItemsViewHolder, position: Int) {
        val currentItem = items[position]
        holder.bind(currentItem, position)
    }

    fun isAllFieldsFilled(): Boolean {
        return enteredValuesMap.size == items.size && enteredValuesMap.values.all {
            it.deliveredQuantity.toString().isNotBlank()
        }
    }

    fun areAllQuantitiesValid(): Boolean {
        for ((index, value) in enteredValuesMap) {
            val enteredQuantity = value.deliveredQuantity.toString().toIntOrNull() ?: 0
            val item = items[index]
            if (enteredQuantity > item.quantity) {
                return false // Quantity entered exceeds item's quantity
            }
        }
        return true
    }

    fun getAllCollectMoneyObjects(): List<ItemsItem> {
        return enteredValuesMap.values.toList()
    }
}