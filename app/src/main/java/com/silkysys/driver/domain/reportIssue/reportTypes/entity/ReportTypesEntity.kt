package com.silkysys.driver.domain.reportIssue.reportTypes.entity

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class ReportTypesEntity(
   val types: ArrayList<ReportTypes>
) {
    data class ReportTypes(
        val id: Int,
        val image: String,
        val icon: String,
        val name: String
    )
}