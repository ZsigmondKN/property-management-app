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
import com.example.team07application.utilitysuppliers.data.UtilitySupplier
import kotlinx.coroutines.launch
import java.time.Instant

class IndividualUtilityBillViewModel(app: Application) : AndroidViewModel(app) {
    private val billDao = AppDatabase.getDatabase(app).billDao()
    private val propertyDao = AppDatabase.getDatabase(app).propertyDao()

    var propertyTenants by mutableStateOf<List<Tenant>>(emptyList())
        private set

    var propertySuppliers by mutableStateOf<List<UtilitySupplier>>(emptyList())
        private set

    fun loadTenantsForProperty(propertyId: Long) {
        viewModelScope.launch {
            val relation = propertyDao.getPropertyWithTenantsUtilityBillsAndSuppliers(propertyId)
            propertyTenants = relation?.tenants ?: emptyList()
            propertySuppliers = relation?.utilitySuppliers ?: emptyList()
        }
    }

    fun updateTenantPaidStatus(
        billId: Long,
        tenantId: Long,
        isPaid: Boolean
    ) {
        viewModelScope.launch {
            val datePaid = if (isPaid) Instant.now() else null
            billDao.updateTenantPaidStatus(
                billId = billId,
                tenantId = tenantId,
                isPaid = isPaid,
                datePaid = datePaid
            )
        }
    }

    fun updateSupplier(billId: Long, supplierId: Long) {
        viewModelScope.launch {
            billDao.updateSupplier(billId, supplierId)
        }
    }

    fun updateBillAmount(
        billId: Long,
        amount: Double
    ) {
        viewModelScope.launch {
            billDao.updateBillAmount(billId, amount)
        }
    }

    fun updateRemindMeDate(billId: Long, millis: Long?) {
        viewModelScope.launch {
            val instant = millis?.let { Instant.ofEpochMilli(it)}
            billDao.updateRemindMeDate(billId, instant)
        }
    }

    fun updateImageAttachment(billId: Long, imagePath: String?){
        viewModelScope.launch {
            billDao.updateImageAttachmentPath(billId, imagePath)
        }
    }

    fun saveChange(
        billId: Long,
        amounts: Map<Long, Double>,
        dueDatesMillis: Map<Long, Long?>,
        remindMeMillis: Long?,
        imagePath: String?,
        amount: Double,
        supplierId: Long
    ) {
        viewModelScope.launch {
            saveTenantAmounts(
                billId = billId,
                amounts = amounts,
                dueDatesMillis = dueDatesMillis
            )

            updateRemindMeDate(
                billId = billId,
                millis = remindMeMillis
            )

            updateImageAttachment(
                billId = billId,
                imagePath = imagePath
            )

            updateBillAmount(
                billId = billId,
                amount = amount
            )

            updateSupplier(
                billId = billId,
                supplierId = supplierId
            )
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

    fun deleteBill(billId: Long) {
        viewModelScope.launch{
            try {
                billDao.deleteTenantBillsForBill(billId)
                billDao.deleteBill(billId)
            } catch(e: Exception){

            }
        }
    }
}