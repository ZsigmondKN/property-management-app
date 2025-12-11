package com.example.team07application.tenant.data
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.team07application.properties.data.Property
import androidx.room.Update
import com.example.team07application.relational.bill.TenantWithTenantBills
import com.example.team07application.utilitybills.data.UtilityBill
import kotlinx.coroutines.flow.Flow

@Dao
interface TenantDao {

    @Insert
    suspend fun insert(tenant: Tenant): Long

    @Query("SELECT * FROM tenants")
    fun getAllTenants(): Flow<List<Tenant>>

    @Query("SELECT * FROM tenants WHERE id = :id")
    suspend fun getTenantById(id: Long): Tenant?

    @Query("SELECT * FROM tenants")
    suspend fun getTenantsWithBills(): List<TenantWithTenantBills>

    @Query("""
        SELECT utility_suppliers.utilityType 
        FROM utility_bills 
        INNER JOIN utility_suppliers ON utility_bills.utilitySupplierId = utility_suppliers.id
        WHERE utility_bills.id = :id
        LIMIT 1
        """)
    suspend fun getUtilityTypeFromBillId(id: Long): String?

    @Query("""SELECT properties.address 
        FROM utility_bills 
        INNER JOIN properties ON utility_bills.propertyId = properties.id
        WHERE utility_bills.id=:billId
        LIMIT 1
        """)
    suspend fun getTenantWithPropertyFromTenantId(billId: Long): String?
    @Update
    suspend fun updateTenant(tenant: Tenant)

    @Query("DELETE FROM tenants WHERE id = :id")
    suspend fun deleteTenant(id: Long)
}