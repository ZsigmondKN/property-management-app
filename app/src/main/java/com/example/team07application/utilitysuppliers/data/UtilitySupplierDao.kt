package com.example.team07application.utilitysuppliers.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface UtilitySupplierDao {
    @Insert
    suspend fun insert(utilitySupplier: UtilitySupplier): Long

    @Query("SELECT * FROM utility_suppliers")
    suspend fun getAllUtilitySuppliers(): List<UtilitySupplier>

    @Query("SELECT * FROM utility_suppliers WHERE id = :id")
    suspend fun getUtilitySupplierById(id: Long): UtilitySupplier?

    @Update
    suspend fun updateSupplier(supplier: UtilitySupplier)

    @Query("DELETE FROM utility_suppliers WHERE id = :id")
    suspend fun deleteSupplier(id: Long)
}