package com.example.team07application.tenant.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TenantDao {

    @Insert
    suspend fun insert(tenant: Tenant): Long

    @Query("SELECT * FROM tenants")
    fun getAllTenants(): Flow<List<Tenant>>

    @Query("SELECT * FROM tenants WHERE id = :id")
    suspend fun getTenantById(id: Long): Tenant?

    @Query("UPDATE tenants SET name = :name WHERE id = :id")
    suspend fun updateTenantName(id: Long, name: String)

    @Query("DELETE FROM tenants WHERE id = :id")
    suspend fun deleteTenant(id: Long)
}