package com.example.team07application.location

import java.util.Dictionary

class LocationViewModel {
    var latitude: Double? = null
    var longitude: Double? = null

    var locationAvailability: Boolean = true

    fun setLatLon(latitudeSet: Double, longitudeSet: Double){
        latitude = latitudeSet
        longitude = longitudeSet
    }

    fun getLatLon(): Map<String, Double?> {
        return mapOf(
            "lat" to latitude,
            "lon" to longitude
        )
    }

    fun setPermissionUnavailable(){
        locationAvailability = false
    }
}

