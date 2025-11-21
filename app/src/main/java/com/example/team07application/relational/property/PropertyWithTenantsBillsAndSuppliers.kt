package com.example.team07application.relational.property

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.team07application.bills.data.Bill
import com.example.team07application.properties.data.Property
import com.example.team07application.tenant.data.Tenant
import com.example.team07application.utilitysuppliers.data.UtilitySupplier

data class PropertyWithTenantsBillsAndSuppliers(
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
    val bills: List<Bill>,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = PropertyUtilitySupplierCrossRef::class,
            parentColumn = "propertyId",
            entityColumn = "utilitySupplierId"
        )
    )
    val utilitySuppliers: List<UtilitySupplier>
)
