package com.example.team07application.bills.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.team07application.relational.bill.BillTenantCrossRef
import com.example.team07application.relational.bill.BillWithSupplier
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

    @Query("SELECT * FROM bills WHERE propertyId = :propertyId")
    suspend fun getPropertyBills(propertyId: Long): List<Bill>

    @Transaction
    @Query("SELECT * FROM bills WHERE propertyId = :propertyId")
    suspend fun getPropertyBillsWithTenants(propertyId: Long): List<BillWithTenants>

    @Transaction
    @Query("SELECT * FROM bills WHERE id = :id")
    suspend fun getBillWithSupplier(id: Long): BillWithSupplier?

    @Transaction
    @Query("SELECT * FROM bills WHERE propertyId = :propertyId")
    suspend fun getPropertyBillsWithSupplier(propertyId: Long): List<BillWithSupplier>

    @Query("""
        WITH tenant_bills AS (
            SELECT isPaid FROM tenant_bill_cross_ref
            WHERE billId = :id
        )
        SELECT CASE 
            -- If there are any shares that are unpaid, 
            -- we consider the entire bill as unpaid
            WHEN EXISTS (
                SELECT 1
                FROM tenant_bills
                WHERE isPaid = 0
            )
            THEN 0
            ELSE 1
        END AS result;
    """)
    suspend fun isBillPaid(id: Long): Boolean
}