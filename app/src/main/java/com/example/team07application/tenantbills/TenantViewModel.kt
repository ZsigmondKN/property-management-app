package com.example.team07application.tenantbills

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.team07application.AppDatabase
import com.example.team07application.relational.bill.TenantWithTenantBills
import com.example.team07application.relational.bill.UtilityBillWithTenantsBills
import com.example.team07application.utilitybills.BillFilter
import com.example.team07application.utilitybills.BillSort
import com.example.team07application.utilitybills.BillsState
import com.example.team07application.tenantbills.data.TenantBill
import com.example.team07application.utilitybills.data.UtilityBill
import com.mapbox.maps.extension.style.expressions.dsl.generated.id
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

enum class TenantSort { TOTAL_LATE, TOTAL_DUE }

enum class TenantsFilter { ALL, LATE, DUE}

data class TenantsState(
    val filteredTenants: List<TenantWithTenantBills> = emptyList(),
    val isLoading: Boolean = true
)

class TenantViewModel(app: Application) : AndroidViewModel(app) {
    private val tenantDao = AppDatabase.getDatabase(app.applicationContext).tenantDao()

    var tenantsState by mutableStateOf(TenantsState())
        private set
    var tenantWithProperty = mutableStateOf<Map<Long, String?>>(emptyMap())
        private set
    var tenantWithOverdueBills = mutableStateOf<Map<Long, List<String?>>>(emptyMap())
    var tenantWithUpcomingBills = mutableStateOf<Map<Long, List<String?>>>(emptyMap())

    private var allTenants: List<TenantWithTenantBills> = emptyList()

    var currentFilter by mutableStateOf(TenantsFilter.ALL)

    var currentSort by mutableStateOf(TenantSort.TOTAL_LATE)
    var searchQuery by mutableStateOf("")


    init {
        loadTenants()
    }


    private fun loadTenants() {
        viewModelScope.launch {
            allTenants = tenantDao.getTenantsWithBills()
            updateTenantsState()
        }

    }

    fun refresh() {
        viewModelScope.launch {
            allTenants = tenantDao.getTenantsWithBills()
            updateTenantsState()
        }
    }

    fun onSearch(query: String) {
        searchQuery = query
        updateTenantsState()
    }

    fun onFilter(filter: TenantsFilter) {
        currentFilter = filter
        updateTenantsState()
    }

    fun onSort(sort: TenantSort) {
        currentSort = sort
        updateTenantsState()
    }

    private fun updateTenantsState() {
        val today = java.time.LocalDate.now()
        val zoneId = ZoneId.systemDefault()
        var filtered = allTenants



        filtered = when (currentFilter) {
            TenantsFilter.ALL -> filtered
            TenantsFilter.LATE -> filtered.filter { twb -> isBillLate(twb, today, zoneId) }
            TenantsFilter.DUE -> filtered.filter { twb ->
                isBillUpcoming(twb, today, zoneId)
            }
        }

        if (searchQuery.isNotBlank()) {
            filtered = filtered.filter { twb ->
                twb.tenant.name.contains(searchQuery, ignoreCase = true)
            }
        }

        // sorting
        filtered = when (currentSort) {
            TenantSort.TOTAL_LATE -> filtered.sortedByDescending { twb ->
                twb.tenantBills.count { isBillLate(twb, today, zoneId) }

            }
            TenantSort.TOTAL_DUE -> filtered.sortedByDescending { twb ->
                twb.tenantBills.count{
                    isBillUpcoming(twb, today, zoneId)
                }
            }
        }

        filtered.forEach{(tenant, twb) ->
            if(twb.isNotEmpty()) {
                getProperty(twb[0].billId, tenant.id)
            }
        }

        tenantsState = TenantsState(
            filteredTenants = filtered,
            isLoading = false
        )
    }

    private fun isBillLate(bill: TenantWithTenantBills, today: java.time.LocalDate, zoneId: ZoneId): Boolean {
        return bill.tenantBills.any { tenantBill ->
            val dueDate = tenantBill.dueDate
            !tenantBill.isPaid && dueDate != null && dueDate.atZone(zoneId).toLocalDate().isBefore(today)
        }
    }

    private fun isBillUpcoming(bill: TenantWithTenantBills, today:java.time.LocalDate, zoneId: ZoneId): Boolean{
        return bill.tenantBills.any { tenantBill ->
            val dueDate = tenantBill.dueDate
            !tenantBill.isPaid && dueDate != null && dueDate.atZone(zoneId).toLocalDate()
                .isAfter(today)
        }
    }



    fun loadUtilityType(tenantBills: List<TenantBill>, tenantId: Long, billType: String) {
        val types = mutableListOf<String?>()
        viewModelScope.launch {
            tenantBills.forEach { bill ->
                val type = tenantDao.getUtilityTypeFromBillId(bill.billId)
                types.add(type)
            }
            if(billType == "Overdue")
                tenantWithOverdueBills.value += (tenantId to types)
            else
                tenantWithUpcomingBills.value += (tenantId to types)

        }
    }

    fun getProperty(billId: Long, tenantId: Long){
        viewModelScope.launch{
            val prop = tenantDao.getTenantWithPropertyFromTenantId(billId)
            tenantWithProperty.value += (tenantId to prop)
        }
    }


}