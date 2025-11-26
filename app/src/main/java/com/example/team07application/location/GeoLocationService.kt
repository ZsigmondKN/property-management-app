package com.example.team07application.location

import android.content.Context
import android.location.LocationManager
import java.security.Security
import android.util.Log

class GeoLocationService(context: Context, viewModel: LocationViewModel) {
    var locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    var listener : GeoLocationListener? = null

    val locationViewModel = viewModel
    init {
        this.start()
    }

    fun start() {
        try {
            listener = GeoLocationListener()
            listener?.locationViewModel = locationViewModel
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER,
                1000, 0.0f, listener!!)
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER,
                1000, 0.0f, listener!!)
        } catch (ex: SecurityException) {
            listener = null
            locationViewModel.setPermission(false)
        }
    }

    fun stop(){
        listener?.let{locationManager.removeUpdates(it) }
        listener = null
    }
}