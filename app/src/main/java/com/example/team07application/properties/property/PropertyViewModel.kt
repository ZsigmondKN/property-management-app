package com.example.team07application.properties.property

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.team07application.AppDatabase
import com.example.team07application.properties.data.Property
import com.example.team07application.relational.property.PropertyTenantCrossRef
import com.example.team07application.relational.property.PropertyWithTenantsUtilityBillsAndSuppliers
import com.example.team07application.tenant.data.Tenant
import kotlinx.coroutines.launch

class PropertyViewModel(app: Application) : AndroidViewModel(app) {
    private val database = AppDatabase.getDatabase(app.applicationContext)
    private val propertyDao = database.propertyDao()
    private val tenantDao = database.tenantDao()
    var propertyDetails  by mutableStateOf<PropertyWithTenantsUtilityBillsAndSuppliers?>(null)
        private set
    var isEditing by mutableStateOf(false)
        private set
    var noMapAlert by mutableStateOf(false)
        private set
    var deleteWarning by mutableStateOf(false)
        private set
    var editableProperty by mutableStateOf<Property?>(null)
        private set
    var editableTenants by mutableStateOf<List<Tenant>>(emptyList())
        private set

    private fun resetEditableState() {
        propertyDetails?.let { details ->
            editableProperty = details.property.copy()
            editableTenants = details.tenants.map { it.copy() }
        }
    }

    fun switchEditState() {
        resetEditableState()
        isEditing = !isEditing
    }

    fun switchShowNoMapAlert() {
        noMapAlert = !noMapAlert
    }

    fun switchDeleteWarningState() {
        deleteWarning = !deleteWarning
    }

    fun updateEditableProperty(temp: Property) {
        editableProperty = temp
    }

    fun updateEditableTenant(index: Int, updated: Tenant) {
        editableTenants = editableTenants.toMutableList().apply {
            set(index, updated)
        }
    }

    fun removeEditableTenant(index: Int) {
        editableTenants = editableTenants.toMutableList().apply {
            removeAt(index)
        }
    }

    // Return the index and the Tenant that was added
    // so the UI can immediately open the edit drawer
    fun addEditableTenant(): Pair<Int, Tenant> {
        val newTenant = Tenant(name = "", email = "", phoneNumber = "")
        editableTenants = editableTenants.toMutableList().apply {
            add(newTenant)
        }
        val index = (editableTenants.size - 1)
        return index to editableTenants[index]
    }

    suspend fun loadPropertyDetails(propertyId: Long) {
            propertyDetails  = propertyDao.getPropertyWithTenantsUtilityBillsAndSuppliers(propertyId)
            resetEditableState()
    }

    suspend fun syncProperty(newProperty: Property) {
        if (propertyDetails?.property != newProperty) {
            propertyDao.updateProperty(newProperty)
        }
    }

    suspend fun syncTenantList(propertyId: Long, newTenantList: List<Tenant>) {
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
    }

    fun syncAll(propertyId: Long, newProperty: Property, newTenantList: List<Tenant>) {
        viewModelScope.launch {
            try {
                syncProperty(newProperty)
                syncTenantList(propertyId, newTenantList)
                loadPropertyDetails(propertyId)
                isEditing = false
            } catch (e: Exception) {
                Log.e("PropertyViewModel", "Edit on property failed", e)
            }
        }
    }

    fun deleteProperty(propertyId: Long) {
        viewModelScope.launch {
            try {
            propertyDao.deleteProperty(propertyId)
            deleteWarning = false
            } catch (e: Exception) {
                Log.e("PropertyViewModel", "Delete property failed", e)
            }
        }
    }
}