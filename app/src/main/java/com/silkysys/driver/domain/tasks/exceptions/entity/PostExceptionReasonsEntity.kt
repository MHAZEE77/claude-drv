package com.silkysys.driver.domain.tasks.exceptions.entity

import com.silkysys.driver.data.tasks.exceptions.dto.Shipment

data class PostExceptionReasonsEntity(
    val id:Int?,
    val deliveryAddress:String?,
    val notes:String?,
    val message:String?,
    val shipment: Shipment?
)
