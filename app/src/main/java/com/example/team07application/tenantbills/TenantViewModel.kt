package com.example.team07application.tenantbills

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.team07application.AppDatabase
import com.example.team07application.relational.bill.TenantWithTenantBills
import kotlinx.coroutines.launch

class TenantViewModel(app: Application) : AndroidViewModel(app) {
    private val tenantDao = AppDatabase.getDatabase(app.applicationContext).tenantDao()

    var tenantsWithTenantBills = mutableStateOf<List<TenantWithTenantBills>>(emptyList())
        private set


    init {
        loadTenants()
    }


    private fun loadTenants() {
        viewModelScope.launch {
            val tens = tenantDao.getTenantsWithBills()
            tenantsWithTenantBills.value = tens
        }
    }
}