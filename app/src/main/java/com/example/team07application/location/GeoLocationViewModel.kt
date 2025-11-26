package com.example.team07application.location

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.app.ActivityCompat
import java.util.Dictionary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.launch
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application


class LocationViewModel(application: Application) : AndroidViewModel(application) {

    private val LAT_KEY = doublePreferencesKey("lat")
    private val LON_KEY = doublePreferencesKey("lon")
    private val latLon1 = MutableStateFlow<LatLon?>(null)
    val latLon = latLon1.asStateFlow()


    private var firstLoad = true
    var locationAvailability: Boolean = true

    init {
        loadStoredLocation()
    }
    private fun loadStoredLocation() {
        viewModelScope.launch {
            application.locationDataStore.data.collect { prefs ->
                val lat = prefs[LAT_KEY]
                val lon = prefs[LON_KEY]

                if (lat != null && lon != null && firstLoad) {
                    latLon1.value = LatLon(lat, lon)
                }
                firstLoad = false
            }
        }
    }
    fun setLatLon(latitude: Double, longitude: Double) {
        latLon1.value = LatLon(latitude, longitude)
        Log.i("LocationView", latLon.value.toString())
        saveLocation(latitude, longitude)
        //resetLocation()
    }

    private fun saveLocation(lat: Double, lon: Double) {
        viewModelScope.launch {
            application.locationDataStore.edit { prefs ->
                prefs[LAT_KEY] = lat
                prefs[LON_KEY] = lon
            }
        }
    }

    fun resetLocation(){
        viewModelScope.launch {
            application.locationDataStore.edit { prefs ->
                prefs.clear()
            }
        }
    }


    fun setPermission(status: Boolean){
        locationAvailability = status
    }



    fun hasPermission(applicationContext: Context): Boolean {
        return PackageManager.PERMISSION_GRANTED ==
                ActivityCompat.checkSelfPermission(
                    applicationContext, android.Manifest.permission.ACCESS_FINE_LOCATION)
    }
}

data class LatLon(
    val lat: Double?,
    val lon: Double?
)