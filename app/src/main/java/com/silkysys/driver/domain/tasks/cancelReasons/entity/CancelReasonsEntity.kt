package com.silkysys.driver.domain.tasks.cancelReasons.entity

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class CancelReasonsEntity(
    val reasons: List<Reasons>
){
    data class Reasons(
        val id: Int,
        val code: String,
        val description: String,
        val type: String)
}