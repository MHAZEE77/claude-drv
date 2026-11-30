package com.silkysys.driver.domain.tasks.completeOptions.entity

/**
 *
 * Created by: Mahmoud Ibrahim on 8/29/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class CompleteOptionsEntity(
    val completeOption: ArrayList<CompleteOption>)
    {
    data class CompleteOption(
        val id: Int,
        val name: String,
        val fields: ArrayList<Fields>
        )
    {
        override fun toString(): String {
            return name
        }
        data class Fields(
            val name: String,
            val type: String

        )

    }
}