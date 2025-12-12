package com.example.team07application.utilitybills.utilitybill

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.team07application.AppDatabase
import com.example.team07application.tenant.data.Tenant
import com.example.team07application.tenantbills.data.TenantBill
import kotlinx.coroutines.launch
import java.time.Instant

class IndividualUtilityBillViewModel(app: Application) : AndroidViewModel(app) {
    private val billDao = AppDatabase.getDatabase(app).billDao()
    private val propertyDao = AppDatabase.getDatabase(app).propertyDao()

    var propertyTenants by mutableStateOf<List<Tenant>>(emptyList())
        private set

    fun loadTenantsForProperty(propertyId: Long) {
        viewModelScope.launch {
            val relation = propertyDao.getPropertyWithTenantsUtilityBillsAndSuppliers(propertyId)
            propertyTenants = relation?.tenants ?: emptyList()
        }
    }

    fun saveTenantAmounts(
        billId: Long,
        amounts: Map<Long, Double>,
        dueDatesMillis: Map<Long, Long?>
    ) {
        viewModelScope.launch {
            val existing = billDao.getBillWithTenants(billId)
            val existingTenantIds = existing?.tenantBills?.map { it.tenantId } ?: emptyList()

            val newTenantIds = amounts.keys.toList()
            val removedTenantIds = existingTenantIds.filter { it !in newTenantIds }

            if (removedTenantIds.isNotEmpty()) {
                billDao.deleteTenantBill(billId, removedTenantIds)
            }
            amounts.forEach { (tenantId, amount) ->
                val tenantBill = TenantBill(
                    tenantId = tenantId,
                    billId = billId,
                    amount = amount,
                    isPaid = false,
                    datePaid = null,
                    dueDate = dueDatesMillis[tenantId]?.let { millis ->
                        Instant.ofEpochMilli(millis)
                    }
                )
                billDao.addTenantToBill(tenantBill)
            }
        }
    }
}