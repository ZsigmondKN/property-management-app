package com.example.team07application.properties.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.team07application.relational.property.PropertyWithBills
import com.example.team07application.relational.property.PropertyWithTenants
import com.example.team07application.relational.property.PropertyWithTenantsAndBills
import com.example.team07application.relational.property.PropertyTenantCrossRef
import com.example.team07application.relational.property.PropertyBillCrossRef

@Dao
interface PropertyDao {
    @Insert
    suspend fun insert(property: Property)

    @Insert
    suspend fun addTenantToProperty(crossRef: PropertyTenantCrossRef)

    @Insert
    suspend fun addBillToProperty(crossRef: PropertyBillCrossRef)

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
    suspend fun getPropertyWithTenantsAndBills(id: Long): PropertyWithTenantsAndBills?
}