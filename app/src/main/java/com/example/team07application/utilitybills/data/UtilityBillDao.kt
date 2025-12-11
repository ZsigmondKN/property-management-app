package com.example.team07application.utilitybills.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.team07application.relational.bill.UtilityBillWithTenantsBills
import com.example.team07application.tenantbills.data.TenantBill
import java.time.Instant

@Dao
interface UtilityBillDao {
    @Insert
    suspend fun insert(bill: UtilityBill)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addTenantToBill(crossRef: TenantBill)

    @Query("DELETE FROM tenant_bills WHERE billId = :billId AND tenantId IN (:tenantIds)")
    suspend fun deleteTenantBill(billId: Long, tenantIds: List<Long>)

    @Query("SELECT * FROM utility_bills")
    suspend fun getAllBills(): List<UtilityBill>

    @Query("SELECT * FROM utility_bills WHERE id = :id")
    suspend fun getBillById(id: Long): UtilityBill?

    @Transaction
    @Query("SELECT * FROM utility_bills")
    suspend fun getAllBillsWithTenants(): List<UtilityBillWithTenantsBills>

    @Transaction
    @Query("SELECT * FROM utility_bills WHERE id = :id")
    suspend fun getBillWithTenants(id: Long): com.example.team07application.relational.bill.UtilityBillWithTenantsBills?

    @Query("SELECT * FROM utility_bills WHERE propertyId = :propertyId")
    suspend fun getPropertyBills(propertyId: Long): List<UtilityBill>

    @Transaction
    @Query("SELECT * FROM utility_bills WHERE propertyId = :propertyId")
    suspend fun getPropertyBillsWithTenants(propertyId: Long): List<com.example.team07application.relational.bill.UtilityBillWithTenantsBills>

    @Transaction
    @Query("SELECT * FROM utility_bills WHERE id = :id")
    suspend fun getBillWithSupplier(id: Long): com.example.team07application.relational.bill.UtilityBillWithUtilitySupplier?

    @Transaction
    @Query("SELECT * FROM utility_bills WHERE propertyId = :propertyId")
    suspend fun getPropertyBillsWithSupplier(propertyId: Long): List<com.example.team07application.relational.bill.UtilityBillWithUtilitySupplier>

    @Query("""
        SELECT CASE 
            -- If there are any amounts that are unpaid, 
            -- we consider the entire bill as unpaid
            WHEN EXISTS (
                SELECT 1
                FROM tenant_bills
                WHERE billId = :id
                AND tenant_bills.isPaid = 0
            )
            THEN 0
            ELSE 1
        END AS result;
    """)
    suspend fun isBillPaid(id: Long): Boolean

    @Query("""
        UPDATE tenant_bills
        SET isPaid = :isPaid,
            datePaid = :datePaid
        WHERE billId = :billId AND tenantId = :tenantId
    """)
    suspend fun updateTenantPaidStatus(billId: Long, tenantId: Long, isPaid: Boolean, datePaid: Instant?)

    @Query("UPDATE utility_bills SET amount = :amount WHERE id = :billId")
    suspend fun updateBillAmount(billId: Long, amount: Double)

    @Query("UPDATE utility_bills SET utilitySupplierId = :supplierId WHERE id = :billId")
    suspend fun updateSupplier(billId: Long, supplierId: Long)

    @Query("UPDATE utility_bills SET remindMeDate = :remindMeDate WHERE id = :billId")
    suspend fun updateRemindMeDate(
        billId: Long,
        remindMeDate: Instant?
    )

    @Query("UPDATE utility_bills SET imageAttachmentPath = :imagePath WHERE id = :billId")
    suspend fun updateImageAttachmentPath(
        billId: Long,
        imagePath: String?
    )
    @Query("DELETE FROM tenant_bills WHERE billId = :billId")
    suspend fun deleteTenantBillsForBill(billId: Long)

    @Query("DELETE From utility_bills WHERE id = :billId")
    suspend fun deleteBill(billId: Long)
}