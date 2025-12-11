package com.example.team07application.properties.list

import android.app.Application
import android.location.Location
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.team07application.AppDatabase
import com.example.team07application.location.LatLon
import com.example.team07application.relational.property.PropertyWithTenantsUtilityBillsAndSuppliers
import com.example.team07application.properties.data.Property
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PropertyListViewModel(app: Application) : AndroidViewModel(app) {
    private val propertyDao = AppDatabase.getDatabase(app.applicationContext).propertyDao()

    var propertyWithTenantsUtilityBillsAndSuppliers =
        mutableStateOf<List<PropertyWithTenantsUtilityBillsAndSuppliers>>(emptyList())
        private set

    var loading = mutableStateOf(true)
        private set

    init {
        // initial load without a user location
        refreshProperties(null)
    }

    fun refreshProperties(userLatLon: LatLon?) {
        viewModelScope.launch {
            loading.value = true
            val props = withContext(Dispatchers.IO) { propertyDao.getAllProperties() }
            val list = props.mapNotNull {
                withContext(Dispatchers.IO) { propertyDao.getPropertyWithTenantsUtilityBillsAndSuppliers(it.id) }
            }
            propertyWithTenantsUtilityBillsAndSuppliers.value = sortByDistance(list, userLatLon)
            loading.value = false
        }
    }

    fun insertProperty(property: Property, userLatLon: LatLon?) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { propertyDao.insert(property) }
            // refresh after insert
            refreshProperties(userLatLon)
        }
    }

    private fun sortByDistance(
        list: List<PropertyWithTenantsUtilityBillsAndSuppliers>,
        userLatLon: LatLon?
    ): List<PropertyWithTenantsUtilityBillsAndSuppliers> {
        val uLat = userLatLon?.lat
        val uLon = userLatLon?.lon
        if (uLat == null || uLon == null) return list

        val userLoc = Location("user").apply {
            latitude = uLat
            longitude = uLon
        }

        return list.sortedWith(compareBy { pwt ->
            val pLat = pwt.property.latitude
            val pLon = pwt.property.longitude
            if (pLat != null && pLon != null) distanceMeters(userLoc, pLat, pLon)
            else Double.POSITIVE_INFINITY
        })
    }

    private fun distanceMeters(userLoc: Location, propLat: Double, propLon: Double): Double {
        val propLoc = Location("property").apply {
            latitude = propLat
            longitude = propLon
        }
        return userLoc.distanceTo(propLoc).toDouble()
    }
}