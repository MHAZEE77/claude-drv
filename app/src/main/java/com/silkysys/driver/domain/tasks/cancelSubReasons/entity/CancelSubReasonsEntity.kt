package com.silkysys.driver.domain.tasks.cancelSubReasons.entity

/**
 *
 * Created by: Mahmoud Ibrahim on 8/14/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class CancelSubReasonsEntity(
    val reasons: List<Reasons>
){
    data class Reasons(
        val id: Int,
        val name: String,
        val parent_id: Int
        )
}