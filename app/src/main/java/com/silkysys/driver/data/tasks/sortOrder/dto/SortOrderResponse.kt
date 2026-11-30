package com.silkysys.driver.data.tasks.sortOrder.dto

import com.google.gson.annotations.SerializedName

data class SortOrderResponse(

	@SerializedName("total_packages")
	val totalPackages: String? = null,

	@SerializedName("code")
	val code: String? = null,

	@SerializedName("delivery_date")
	val dateAndSlot: String? = null,

	@SerializedName("orders")
	val orders: List<OrdersItem?>? = null,

	@SerializedName("id")
	val id: Int? = null,

	@SerializedName("total_orders")
	val totalOrders: String? = null,

	@SerializedName("departure_time")
	val departureTime: String? = null,

	@SerializedName("status")
	val status: String? = null
)

data class OrdersItem(

	@SerializedName("delivery_address")
	val deliveryAddress: String? = null,

	@SerializedName("code")
	val code: String? = null,

	@SerializedName("quantity")
	val quantity: String? = null,

	@SerializedName("latitude")
	val latitude: String? = null,

	@SerializedName("id")
	val id: Int? = null,

	@SerializedName("estimated_delivery_distance")
	val estimatedDeliveryDistance: String? = null,

	@SerializedName("cod_amount")
	val codAmount: String? = null,

	@SerializedName("delivery_date")
	val estmiatedDeliveryTime: String? = null,

	@SerializedName("status")
	val status: String? = null,

	@SerializedName("longitude")
	val longitude: String? = null
)
