package com.example.team07application.utilitybills

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.team07application.AppDatabase
import com.example.team07application.relational.bill.UtilityBillWithTenantsBills
import com.example.team07application.tenantbills.data.TenantBill
import com.example.team07application.tenant.data.Tenant
import com.example.team07application.relational.property.PropertyWithTenantsUtilityBillsAndSuppliers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

enum class BillFilter { ALL, PAID, DUE, LATE }
enum class BillSort { DUE_DATE, ISSUE_DATE, AMOUNT, NAME }

data class BillsState(
    val filteredBills: List<UtilityBillWithTenantsBills> = emptyList(),
    val isLoading: Boolean = true
)

class BillsViewModel(app: Application) : AndroidViewModel(app) {
    private val billDao = AppDatabase.getDatabase(app).billDao()
    private val propertyDao = AppDatabase.getDatabase(app).propertyDao()

    var billsState by mutableStateOf(BillsState())
        private set

    private var allBills: List<UtilityBillWithTenantsBills> = emptyList()
    var searchQuery by mutableStateOf("")
    var currentFilter by mutableStateOf(BillFilter.ALL)
    var currentSort by mutableStateOf(BillSort.DUE_DATE)

    // load bills
    init {
        loadBills()
    }

    suspend fun getTenantsForProperty(propertyId: Long): List<Tenant> {
        val propertyWithTenant: PropertyWithTenantsUtilityBillsAndSuppliers? =
            propertyDao.getPropertyWithTenantsUtilityBillsAndSuppliers(propertyId)
        return propertyWithTenant?.tenants ?: emptyList()
    }

    fun loadBills() {
        viewModelScope.launch {
            allBills = billDao.getAllBillsWithTenants()
            updateBillsState()
        }
    }

    // callbacks
    fun onSearch(query: String) {
        searchQuery = query
        updateBillsState()
    }

    fun onFilter(filter: BillFilter) {
        currentFilter = filter
        updateBillsState()
    }

    fun onSort(sort: BillSort) {
        currentSort = sort
        updateBillsState()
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
            loadBills()
        }
    }

    private fun updateBillsState() {
        val today = java.time.LocalDate.now()
        val zoneId = ZoneId.systemDefault()
        var filtered = allBills

        // searching
        if (searchQuery.isNotBlank()) {
            filtered = filtered.filter {
                it.utilitySupplier.name.contains(searchQuery, ignoreCase = true)
            }
        }

        // tab filters
        filtered = when (currentFilter) {
            BillFilter.ALL -> filtered
            BillFilter.PAID -> filtered.filter { it.isPaid }
            BillFilter.DUE -> filtered.filter { billWithTenants ->
                !billWithTenants.isPaid && !isBillLate(billWithTenants, today, zoneId)
            }
            BillFilter.LATE -> filtered.filter { billWithTenants ->
                !billWithTenants.isPaid && isBillLate(billWithTenants, today, zoneId)
            }
        }

        // sorting
        filtered = when (currentSort) {
            BillSort.DUE_DATE -> filtered.sortedBy { billWithTenants ->
                billWithTenants.tenantBills.mapNotNull { it.dueDate }.minOrNull() ?: billWithTenants.bill.issueDate
            }
            BillSort.ISSUE_DATE -> filtered.sortedBy { it.bill.issueDate }
            BillSort.AMOUNT -> filtered.sortedByDescending { it.bill.amount }
            BillSort.NAME -> filtered.sortedBy { it.utilitySupplier.name }
        }

        billsState = BillsState(
            filteredBills = filtered,
            isLoading = false
        )
    }

    private fun isBillLate(bill: UtilityBillWithTenantsBills, today: java.time.LocalDate, zoneId: ZoneId): Boolean {
        return bill.tenantBills.any { tenantBill ->
            val dueDate = tenantBill.dueDate
            !tenantBill.isPaid && dueDate != null && dueDate.atZone(zoneId).toLocalDate().isBefore(today)
        }
    }
}