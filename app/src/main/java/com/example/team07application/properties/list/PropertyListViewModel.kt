package com.example.team07application.properties.list

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.team07application.AppDatabase
import com.example.team07application.relational.property.PropertyWithTenantsUtilityBillsAndSuppliers
import kotlinx.coroutines.launch

class PropertyListViewModel(app: Application) : AndroidViewModel(app) {
    private val propertyDao = AppDatabase.getDatabase(app.applicationContext).propertyDao()

    var propertyWithTenantsUtilityBillsAndSuppliers = mutableStateOf<List<PropertyWithTenantsUtilityBillsAndSuppliers>>(emptyList())
        private set

    init {
        loadProperties()
    }

    private fun loadProperties() {
        viewModelScope.launch {
            val props = propertyDao.getAllProperties()
            val list = props.mapNotNull { propertyDao.getPropertyWithTenantsUtilityBillsAndSuppliers(it.id) }
            propertyWithTenantsUtilityBillsAndSuppliers.value = list
        }
    }
}