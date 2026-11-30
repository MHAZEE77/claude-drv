package com.silkysys.driver.domain.tasks.sortOrder.entity

data class SortOrderEntity(
    val id: Int?,
    val totalPackages: String?,
    val totalOrders: String?,
    val code: String?,
    val dateAndSlot: String?,
    val startTime: String?,
    val status: String?,
    val orders: List<OrderItem?>?
) {
    data class OrderItem(
        val orderId:Int?,
        val deliveryAddress: String?,
        val code: String?,
        val quantity: String?,
        val latitude: String?,
        val estimatedDeliveryDistance: String?,
        val codAmount: String?,
        val estmiatedDeliveryTime: String?,
        val longitude: String?,
    )
}