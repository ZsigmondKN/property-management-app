package com.example.team07application.properties.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.team07application.relational.property.PropertyWithTenantsUtilityBillsAndSuppliers
import com.example.team07application.relational.property.PropertyTenantCrossRef
import com.example.team07application.relational.property.PropertyUtilityBillCrossRef
import com.example.team07application.relational.property.PropertyUtilitySupplierCrossRef

@Dao
interface PropertyDao {
    @Insert
    suspend fun insert(property: Property)

    @Insert
    suspend fun addTenantToProperty(crossRef: PropertyTenantCrossRef)

    @Insert
    suspend fun addBillToProperty(crossRef: PropertyUtilityBillCrossRef)

    @Insert
    suspend fun addUtilitySupplierToProperty(crossRef: PropertyUtilitySupplierCrossRef)

    @Query("SELECT * FROM properties")
    suspend fun getAllProperties(): List<Property>

    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getPropertyById(id: Long): Property?

    @Transaction
    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getPropertyWithTenantsUtilityBillsAndSuppliers(id: Long): PropertyWithTenantsUtilityBillsAndSuppliers?

    @Query("UPDATE properties SET accessInstructions = :accessInstructions WHERE id = :id")
    suspend fun updateAccessInstructions(id: Long, accessInstructions: String)

    @Query("UPDATE properties SET accessInstructions = NULL WHERE id = :id")
    suspend fun deleteAccessInstructions(id: Long)
}