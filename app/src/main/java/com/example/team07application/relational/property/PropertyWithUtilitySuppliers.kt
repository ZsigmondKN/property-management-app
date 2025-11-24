package com.example.team07application.relational.property

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.team07application.properties.data.Property
import com.example.team07application.utilitysuppliers.data.UtilitySupplier

data class PropertyWithUtilitySuppliers(
    @Embedded val property: Property,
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
