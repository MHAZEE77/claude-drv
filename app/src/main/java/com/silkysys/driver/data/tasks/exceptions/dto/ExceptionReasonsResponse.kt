package com.silkysys.driver.data.tasks.exceptions.dto

import com.google.gson.annotations.SerializedName

data class ExceptionReasonsResponse(


	@SerializedName("id")
	val id: Int? = null,

	@SerializedName("reason")
	val reason: String? = null,

)
