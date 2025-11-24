package com.example.team07application.utilitysuppliers.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface UtilitySupplierDao {
    @Insert
    suspend fun insert(utilitySupplier: UtilitySupplier): Long

    @Query("SELECT * FROM utility_suppliers")
    suspend fun getAllUtilitySuppliers(): List<UtilitySupplier>

    @Query("SELECT * FROM utility_suppliers WHERE id = :id")
    suspend fun getUtilitySupplierById(id: Long): UtilitySupplier?

    @Query("UPDATE utility_suppliers SET name = :newName WHERE id = :id")
    suspend fun updateUtilitySupplierName(id: Long, newName: String)

    @Query("DELETE FROM utility_suppliers WHERE id = :id")
    suspend fun deleteUtilitySupplier(id: Long)
}