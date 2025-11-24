package com.example.team07application.properties.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.team07application.relational.property.PropertyWithBills
import com.example.team07application.relational.property.PropertyWithTenants
import com.example.team07application.relational.property.PropertyWithTenantsBillsAndSuppliers
import com.example.team07application.relational.property.PropertyTenantCrossRef
import com.example.team07application.relational.property.PropertyBillCrossRef
import com.example.team07application.relational.property.PropertyUtilitySupplierCrossRef

@Dao
interface PropertyDao {
    @Insert
    suspend fun insert(property: Property)

    @Insert
    suspend fun addTenantToProperty(crossRef: PropertyTenantCrossRef)

    @Insert
    suspend fun addBillToProperty(crossRef: PropertyBillCrossRef)

    @Insert
    suspend fun addUtilitySupplierToProperty(crossRef: PropertyUtilitySupplierCrossRef)

    @Query("SELECT * FROM properties")
    suspend fun getAllProperties(): List<Property>

    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getPropertyById(id: Long): Property?

    @Transaction
    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getPropertyWithTenants(id: Long): PropertyWithTenants?

    @Transaction
    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getPropertyWithBills(id: Long): PropertyWithBills?

    @Transaction
    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getPropertyWithTenantsBillsAndSuppliers(id: Long): PropertyWithTenantsBillsAndSuppliers?

    @Query("UPDATE properties SET directionsToProperty = :directions WHERE id = :id")
    suspend fun updateDirectionsToProperty(id: Long, directions: String)
}