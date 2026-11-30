package com.silkysys.driver.data.tasks.exceptions.dto

import com.google.gson.annotations.SerializedName

data class PostExceptionReasonsResponse(


	@field:SerializedName("delivery_address")
	val deliveryAddress: String? = null,

	@field:SerializedName("notes")
	val notes: String? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("shipment")
	val shipment: Shipment? = null,

)

data class Shipment(

	@field:SerializedName("sender_name")
	val senderName: String? = null,

	@field:SerializedName("delivery_date")
	val deliveryDate: Any? = null,


	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("receiver_name")
	val receiverName: String? = null,

	@field:SerializedName("sender_address")
	val senderAddress: String? = null,

	@field:SerializedName("receiver_address")
	val receiverAddress: String? = null,

	)

