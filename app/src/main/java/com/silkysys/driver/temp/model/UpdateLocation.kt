package com.silkysys.driver.temp.model

import io.realm.RealmObject

open class UpdateLocation(
    var latitude: String = "",
    var longitude: String = "",
    var timestamp: String = "",
    var altitude: String = "",
    var speed_accuracy: String = "",
    var degrees: String = "",
    var speed: String = ""
): RealmObject()