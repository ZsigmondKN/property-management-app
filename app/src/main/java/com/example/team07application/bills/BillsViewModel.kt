package com.example.team07application.bills

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.team07application.AppDatabase
import com.example.team07application.relational.bill.BillWithTenants
import kotlinx.coroutines.launch

enum class BillFilter { ALL, PAID, DUE, LATE }
enum class BillSort { DATE, AMOUNT, NAME }

data class BillsState(
    val totalExpenses: Double = 0.0,
    val totalPaid: Double = 0.0,
    val outstanding: Double = 0.0,
    val nextDueAmount: Double = 0.0,
    val nextDueDays: Long? = null,
    val filteredBills: List<BillWithTenants> = emptyList(),
    val isLoading: Boolean = true
)

class BillsViewModel(app: Application) : AndroidViewModel(app) {
    private val billDao = AppDatabase.getDatabase(app).billDao()

    var billsState by mutableStateOf(BillsState())
        private set

    private var allBills: List<BillWithTenants> = emptyList()
    var searchQuery by mutableStateOf("")
    var currentFilter by mutableStateOf(BillFilter.ALL)
    var currentSort by mutableStateOf(BillSort.DATE)

    // load bills
    init {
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

    private fun updateBillsState() {
        TODO("Refactor Logic")
    }
}