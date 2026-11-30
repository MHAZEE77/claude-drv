package com.silkysys.driver.domain.tasks.completeStatus.entity

/**
 *
 * Created by: Mahmoud Ibrahim on 8/29/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class CompleteStatusEntity (
    val completeStatusList: ArrayList<CompleteStatus>
    ){
    data class CompleteStatus(
        val id: Int,
        val code: String,
        val description: String,
        val type: String

    ) {
        override fun toString(): String {
            return description
        }
    }

}