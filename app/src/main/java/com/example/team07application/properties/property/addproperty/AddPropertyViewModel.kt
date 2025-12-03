package com.example.team07application.properties.property.addproperty

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.team07application.AppDatabase
import com.example.team07application.relational.property.PropertyWithTenantsUtilityBillsAndSuppliers
import kotlinx.coroutines.launch


class AddPropertyViewModel(app: Application): AndroidViewModel(app) {
    private val propertyDao = AppDatabase.getDatabase(app.applicationContext).propertyDao()
    var propertyDetails  by mutableStateOf<PropertyWithTenantsUtilityBillsAndSuppliers?>(null)
        private set
    fun loadPropertyDetails(propertyId: Long) {
        viewModelScope.launch {
            propertyDetails  = propertyDao.getPropertyWithTenantsUtilityBillsAndSuppliers(propertyId)
        }
    }
}
