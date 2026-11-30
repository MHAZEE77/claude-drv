package com.silkysys.driver.domain.tasks.exceptions.entity

data class ExceptionReasonsEntity(
    val exceptions: List<ExceptionsReasons>
) {
    data class ExceptionsReasons(
        val id: Int?,
        val reason: String?,
    )
}
