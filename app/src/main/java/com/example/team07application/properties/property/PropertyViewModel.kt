package com.example.team07application.properties.property

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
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
            if (newDirections.isBlank()) {
                propertyDao.deleteAccessInstructions(propertyId)
            } else {
                propertyDao.updateAccessInstructions(propertyId, newDirections)
            }
            loadPropertyDetails(propertyId)
        }
    }

    fun syncTenantList(propertyId: Long, newTenantList: SnapshotStateList<Tenant>) {
        viewModelScope.launch {
            val originalTenants = propertyDetails?.tenants ?: emptyList()
            val newTenantIds = newTenantList.map { it.id }
            val originalTenantIds = originalTenants.map { it.id }

            originalTenants.forEach { oldTenant ->
                if (oldTenant.id !in newTenantIds) {
                    tenantDao.deleteTenant(oldTenant.id)
                }
            }

            newTenantList.forEach { newTenant ->
                if (newTenant.id in originalTenantIds) {
                    val originalTenant = originalTenants.find { it.id == newTenant.id}
                    if (originalTenant != newTenant) { tenantDao.updateTenant(newTenant) }
                } else {
                    val tenantId = tenantDao.insert(Tenant(name = newTenant.name, email = newTenant.email, phoneNumber = newTenant.phoneNumber))
                    propertyDao.addTenantToProperty(PropertyTenantCrossRef(propertyId, tenantId))
                }
            }

            loadPropertyDetails(propertyId)
        }
    }
}