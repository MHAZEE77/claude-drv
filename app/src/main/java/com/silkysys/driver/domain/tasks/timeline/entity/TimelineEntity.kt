package com.silkysys.driver.domain.tasks.timeline.entity


data class TimelineEntity(
    val timeLineList : ArrayList<TimelineData>
){

    data class TimelineData(
        val name: String,
        val date: String,
        val userName: String?,
        val orderCode:String?,
        val notes: String?
    )
}
