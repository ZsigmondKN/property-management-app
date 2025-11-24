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
        val today = java.time.LocalDate.now()

        // searching
        var filtered = if (searchQuery.isBlank()) {
            allBills
        } else {
            allBills.filter {
                it.bill.utilityType.contains(searchQuery, ignoreCase = true)
            }
        }

        // tab filters
        filtered = when (currentFilter) {
            BillFilter.ALL -> filtered
            BillFilter.PAID -> filtered.filter { it.isPaid }
            BillFilter.DUE -> filtered.filter {
                !it.isPaid && (toLocalDate(it.bill.dueDate).isAfter(today) || toLocalDate(it.bill.dueDate).isEqual(today))
            }
            BillFilter.LATE -> filtered.filter {
                !it.isPaid && toLocalDate(it.bill.dueDate).isBefore(today)
            }
        }

        // sorting
        filtered = when (currentSort) {
            BillSort.DATE -> filtered.sortedBy { it.bill.dueDate }
            BillSort.AMOUNT -> filtered.sortedByDescending { it.bill.amount }
            BillSort.NAME -> filtered.sortedBy { it.bill.utilityType }
        }

        // bills overview cards
        val totalExpenses = allBills.sumOf { it.bill.amount }
        val totalPaid = allBills.filter { it.isPaid }.sumOf { it.bill.amount }
        val outstanding = totalExpenses - totalPaid

        val nextDueBill = allBills
            .filter { !it.isPaid && !toLocalDate(it.bill.dueDate).isBefore(today) }
            .minByOrNull { it.bill.dueDate }

        val nextDueAmount = nextDueBill?.bill?.amount ?: 0.0

        val nextDueDays = nextDueBill?.let {
            java.time.temporal.ChronoUnit.DAYS.between(today, toLocalDate(it.bill.dueDate))
        }

        billsState = BillsState(
            totalExpenses = totalExpenses,
            totalPaid = totalPaid,
            outstanding = outstanding,
            nextDueAmount = nextDueAmount,
            nextDueDays = nextDueDays,
            filteredBills = filtered,
            isLoading = false
        )
    }

    private fun toLocalDate(instant: java.time.Instant): java.time.LocalDate {
        return instant.atZone(java.time.ZoneId.systemDefault()).toLocalDate()
    }
}