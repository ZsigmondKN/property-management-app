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
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.util.Log
private const val LOG_TAG = "PropList"

class PropertyListViewModel(app: Application) : AndroidViewModel(app) {
    private val propertyDao = AppDatabase.getDatabase(app.applicationContext).propertyDao()

    var propertyWithTenantsUtilityBillsAndSuppliers =
        mutableStateOf<List<PropertyWithTenantsUtilityBillsAndSuppliers>>(emptyList())
        private set

    var loading = mutableStateOf(true)
        private set

    // One-shot event for newly inserted property id
    private val _insertedPropertyId = MutableSharedFlow<Long>(replay = 0)
    val insertedPropertyId = _insertedPropertyId.asSharedFlow()

    init {
        // initial load without a user location
        refreshProperties(null)
    }

    fun refreshProperties(userLatLon: LatLon?) {
        viewModelScope.launch {
            Log.d(LOG_TAG, "refreshProperties: start")
            loading.value = true
            val props = withContext(Dispatchers.IO) { propertyDao.getAllProperties() }
            val list = props.mapNotNull {
                withContext(Dispatchers.IO) { propertyDao.getPropertyWithTenantsUtilityBillsAndSuppliers(it.id) }
            }
            val sorted = sortByDistance(list, userLatLon)
            Log.d(LOG_TAG, "refreshProperties: loaded=${sorted.size} properties; sampleId=${sorted.firstOrNull()?.property?.id}")
            propertyWithTenantsUtilityBillsAndSuppliers.value = sorted
            loading.value = false
            Log.d(LOG_TAG, "refreshProperties: done")
        }
    }

    /**
     * Insert property and emit the inserted id as a one-shot event.
     *
     * Note: If your DAO insert returns the new id directly, you can use that value instead of
     * reading back the last item. This implementation reads back the list and takes the last id
     * to remain compatible with DAOs that return Unit.
     */
// Add this suspend function to PropertyListViewModel
    suspend fun insertPropertyAndReturnId(property: Property, userLatLon: LatLon?): Long {
        Log.d(LOG_TAG, "insertPropertyAndReturnId: start insert for address='${property.address}', postcode='${property.postcode}'")

        val insertedId = withContext(Dispatchers.IO) {
            try {
                // If your DAO returns Long, this will be the new id.
                val idFromDao = try {
                    propertyDao.insert(property)
                } catch (e: Throwable) {
                    Log.d(LOG_TAG, "insertPropertyAndReturnId: DAO insert did not return id directly: ${e.message}")
                    -1L
                }

                if (idFromDao is Long && idFromDao > 0L) {
                    Log.d(LOG_TAG, "insertPropertyAndReturnId: DAO returned id=$idFromDao")
                    idFromDao
                } else {
                    // Fallback: read back last id
                    val all = propertyDao.getAllProperties()
                    val lastId = all.lastOrNull()?.id ?: -1L
                    Log.d(LOG_TAG, "insertPropertyAndReturnId: fallback read-back lastId=$lastId, count=${all.size}")
                    lastId
                }
            } catch (e: Exception) {
                Log.d(LOG_TAG, "insertPropertyAndReturnId: exception during insert/readback: ${e.message}")
                val all = propertyDao.getAllProperties()
                val lastId = all.lastOrNull()?.id ?: -1L
                Log.d(LOG_TAG, "insertPropertyAndReturnId: fallback after exception lastId=$lastId, count=${all.size}")
                lastId
            }
        }

        Log.d(LOG_TAG, "insertPropertyAndReturnId: obtained insertedId=$insertedId; refreshing properties")

        // Refresh the list on the main viewModelScope (this will call refreshProperties which logs)
        refreshProperties(userLatLon)

        // Emit the one-shot event for UI to react (navigate to new property)
        viewModelScope.launch {
            Log.d(LOG_TAG, "insertPropertyAndReturnId: emitting insertedPropertyId=$insertedId")
            _insertedPropertyId.emit(insertedId)
        }

        return insertedId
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