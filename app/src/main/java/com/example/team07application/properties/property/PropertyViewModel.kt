package com.example.team07application.properties.property

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.team07application.AppDatabase
import com.example.team07application.relational.property.PropertyTenantCrossRef
import com.example.team07application.relational.property.PropertyWithTenantsUtilityBillsAndSuppliers
import com.example.team07application.tenant.data.Tenant
import kotlinx.coroutines.launch

class PropertyViewModel(app: Application) : AndroidViewModel(app) {
    private val propertyDao = AppDatabase.getDatabase(app.applicationContext).propertyDao()
    private val tenantDao = AppDatabase.getDatabase(app.applicationContext).tenantDao()
    var propertyDetails  by mutableStateOf<PropertyWithTenantsUtilityBillsAndSuppliers?>(null)
        private set
    fun loadPropertyDetails(propertyId: Long) {
        viewModelScope.launch {
            propertyDetails  = propertyDao.getPropertyWithTenantsUtilityBillsAndSuppliers(propertyId)
        }
    }

    fun syncAccessInstructions(propertyId: Long, newDirections: String) {
        viewModelScope.launch {
            val originalAccessInstructions = propertyDetails?.property?.accessInstructions ?: ""

            if (originalAccessInstructions != "") {
                propertyDao.updateAccessInstructions(propertyId, originalAccessInstructions)
            } else {
                propertyDao.deleteAccessInstructions(propertyId)
            }

            propertyDao.updateAccessInstructions(propertyId, newDirections)
            loadPropertyDetails(propertyId)
        }
    }

    fun syncTenantNames(propertyId: Long, newNames: MutableList<String>) {
        viewModelScope.launch {
            val originalTenants = propertyDetails?.tenants ?: emptyList()
            val originalSize = originalTenants.size
            val newSize = newNames.size

            originalTenants.forEachIndexed { index, tenant ->
                if (index < newSize) {
                    tenantDao.updateTenantName(tenant.id, newNames[index])
                } else {
                    tenantDao.deleteTenant(tenant.id)
                }
            }

            if (newSize > originalSize) {
                newNames.subList(originalSize, newSize).forEach { name ->
                    val newTenant = Tenant(name = name, email = "", phoneNumber = "")
                    val tenantId = tenantDao.insert(newTenant)
                    propertyDao.addTenantToProperty(PropertyTenantCrossRef(propertyId, tenantId))
                }
            }

            loadPropertyDetails(propertyId)
        }
    }
}