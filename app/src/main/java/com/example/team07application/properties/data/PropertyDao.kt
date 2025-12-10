package com.example.team07application.properties.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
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

    @Update
    suspend fun updateProperty(property: Property)

    @Query("DELETE FROM properties WHERE id = :id")
    suspend fun deleteProperty(id: Long)
}