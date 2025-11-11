package com.example.team07application.bills.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.team07application.relational.bill.BillTenantCrossRef
import com.example.team07application.relational.bill.BillWithTenants

@Dao
interface BillDao {
    @Insert
    suspend fun insert(bill: Bill)

    @Insert
    suspend fun addTenantToBill(crossRef: BillTenantCrossRef)

    @Query("SELECT * FROM bills")
    suspend fun getAllBills(): List<Bill>

    @Query("SELECT * FROM bills WHERE id = :id")
    suspend fun getBillById(id: Long): Bill?

    @Transaction
    @Query("SELECT * FROM bills WHERE id = :id")
    suspend fun getBillWithTenants(id: Long): BillWithTenants?
}