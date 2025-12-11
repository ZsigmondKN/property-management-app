package com.example.team07application.tenantbills

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.team07application.AppDatabase
import com.example.team07application.relational.bill.TenantWithTenantBills
import com.example.team07application.tenantbills.data.TenantBill
import com.example.team07application.utilitybills.data.UtilityBill
import com.mapbox.maps.extension.style.expressions.dsl.generated.id
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch

class TenantViewModel(app: Application) : AndroidViewModel(app) {
    private val tenantDao = AppDatabase.getDatabase(app.applicationContext).tenantDao()

    var tenantsWithTenantBills = mutableStateOf<List<TenantWithTenantBills>>(emptyList())
        private set
    var tenantWithProperty = mutableStateOf<Map<Long, String?>>(emptyMap())
        private set
    var tenantWithOverdueBills = mutableStateOf<Map<Long, List<String?>>>(emptyMap())
    var tenantWithUpcomingBills = mutableStateOf<Map<Long, List<String?>>>(emptyMap())


    init {
        loadTenants()
    }


    private fun loadTenants() {
        viewModelScope.launch {
            val tens = tenantDao.getTenantsWithBills()
            tenantsWithTenantBills.value = tens
            tenantsWithTenantBills.value.forEach{(tenant, twb) ->
                if(twb.isNotEmpty()) {
                    getProperty(twb[0].billId, tenant.id)
                }
            }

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