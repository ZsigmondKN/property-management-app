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
import com.example.team07application.tenantbills.TenantViewModelHolder

class IndividualUtilityBillViewModel(app: Application) : AndroidViewModel(app) {
    private val billDao = AppDatabase.getDatabase(app).billDao()
    private val propertyDao = AppDatabase.getDatabase(app).propertyDao()

    var propertyTenants by mutableStateOf<List<Tenant>>(emptyList())
        private set

    var propertySuppliers by mutableStateOf<List<UtilitySupplier>>(emptyList())
        private set
    var propertyAddress by mutableStateOf<String?>(null)
        private set

    fun loadTenantsForProperty(propertyId: Long) {
        viewModelScope.launch {
            val relation = propertyDao.getPropertyWithTenantsUtilityBillsAndSuppliers(propertyId)
            propertyTenants = relation?.tenants ?: emptyList()
            propertySuppliers = relation?.utilitySuppliers ?: emptyList()

            val property = propertyDao.getPropertyById(propertyId)
            propertyAddress = property?.address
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
            TenantViewModelHolder.refresh()
        }
    }

    fun updateSupplier(billId: Long, supplierId: Long) {
        viewModelScope.launch {
            billDao.updateSupplier(billId, supplierId)
        }
        TenantViewModelHolder.refresh()
    }

    fun updateBillAmount(
        billId: Long,
        amount: Double
    ) {
        viewModelScope.launch {
            billDao.updateBillAmount(billId, amount)
        }
        TenantViewModelHolder.refresh()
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

    fun updateBillNotes(billId: Long, notes: String?) {
        viewModelScope.launch {
            billDao.updateBillNotes(billId, notes)
        }
    }

    fun saveChange(
        billId: Long,
        amounts: Map<Long, Double>,
        dueDatesMillis: Map<Long, Long?>,
        remindMeMillis: Long?,
        imagePath: String?,
        amount: Double,
        supplierId: Long,
        notes: String?,
        onComplete: () -> Unit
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

            updateBillNotes(billId, notes)

            onComplete()
        }
    }

    private suspend fun saveTenantAmounts(
        billId: Long,
        amounts: Map<Long, Double>,
        dueDatesMillis: Map<Long, Long?>
    ) {
        billDao.deleteTenantBillsForBill(billId)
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