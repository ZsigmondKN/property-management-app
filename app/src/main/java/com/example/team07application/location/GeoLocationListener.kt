package com.example.team07application.location

import android.location.Location
import android.location.LocationListener
import android.util.Log

class GeoLocationListener : LocationListener {
    var locationViewModel : LocationViewModel? = null

    override fun onLocationChanged(location: Location) {
        locationViewModel?.setLatLon(location.latitude, location.longitude)
    }
}