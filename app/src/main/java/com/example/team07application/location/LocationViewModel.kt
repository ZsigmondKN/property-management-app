package com.example.team07application.location

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.app.ActivityCompat
import java.util.Dictionary


class LocationViewModel {
    var latitude: Double? = null
    var longitude: Double? = null

    var locationAvailability: Boolean = true

    fun setLatLon(latitudeSet: Double, longitudeSet: Double){
        latitude = latitudeSet
        longitude = longitudeSet
        Log.i("LOCATIONView", latitude.toString())
        Log.i("LOCATIONView", longitude.toString())
    }

    fun getLatLon(): Map<String, Double?> {
        //Log.i("LOCATIONReturn", latitude.toString())
        //Log.i("LOCATIONReturn", longitude.toString())
        return mapOf(
            "lat" to latitude,
            "lon" to longitude
        )
    }

    fun setPermission(status: Boolean){
        locationAvailability = status
    }


    fun permissionAvailable(): Boolean{
        return locationAvailability
    }

    fun hasPermission(applicationContext: Context): Boolean {
        return PackageManager.PERMISSION_GRANTED ==
                ActivityCompat.checkSelfPermission(
                    applicationContext, android.Manifest.permission.ACCESS_FINE_LOCATION)
    }

    private val GPS_LOCATION_PERMISSION_REQUEST = 1

    fun requestFineLocationPermission(activity: Activity) {
        ActivityCompat.requestPermissions(activity,
            arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION),
            GPS_LOCATION_PERMISSION_REQUEST
        )

    }


}