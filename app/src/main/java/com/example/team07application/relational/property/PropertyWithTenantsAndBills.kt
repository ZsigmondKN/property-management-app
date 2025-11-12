package com.example.team07application.relational.property

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.team07application.bills.data.Bill
import com.example.team07application.properties.data.Property
import com.example.team07application.tenant.data.Tenant

data class PropertyWithTenantsAndBills(
    @Embedded val property: Property,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = PropertyTenantCrossRef::class,
            parentColumn = "propertyId",
            entityColumn = "tenantId"
        )
    )
    val tenants: List<Tenant>,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = PropertyBillCrossRef::class,
            parentColumn = "propertyId",
            entityColumn = "billId"
        )
    )
    val bills: List<Bill>
)
