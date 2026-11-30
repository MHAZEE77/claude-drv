package com.silkysys.driver.domain.tasks.pod.entity

import okhttp3.MultipartBody

/**
 *
 * Created by: Mahmoud Ibrahim on 8/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

data class SelectedPodEntity(
    var verificationCode: String="",
    var idPicture: MultipartBody.Part? = null,
    var taskPicture: MultipartBody.Part? = null,
    var signature: MultipartBody.Part? = null
)