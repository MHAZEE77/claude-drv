package com.silkysys.driver.data.tasks.collectItems.request

import com.google.gson.annotations.SerializedName

data class CollectItemsRequest(

    @field:SerializedName("cash_amount")
    val cashAmount: String? = null,

    @field:SerializedName("notes")
    val notes: String? = null,

    @field:SerializedName("packages")
    val packages: List<PackagesItem?>? = null,

    @field:SerializedName("order_id")
    val orderId: String? = null
)

data class ItemsItem(

    @field:SerializedName("quantity")
    val quantity: String? = null,

    @field:SerializedName("item_name")
    val itemName: String? = null,

    @field:SerializedName("delivered_quantity")
    val deliveredQuantity: String? = null
)

data class PackagesItem(

    @field:SerializedName("code")
    val code: String? = null,

    @field:SerializedName("items")
    val items: List<ItemsItem?>? = null
)

