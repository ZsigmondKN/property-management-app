package com.example.team07application.relational.property

import androidx.room.Entity
import androidx.room.ForeignKey
import com.example.team07application.properties.data.Property
import com.example.team07application.utilitysuppliers.data.UtilitySupplier

@Entity(
    tableName = "property_utility_supplier_cross_ref",
    primaryKeys = ["propertyId", "utilitySupplierId"],
    foreignKeys = [
        ForeignKey(
            entity = Property::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UtilitySupplier::class,
            parentColumns = ["id"],
            childColumns = ["utilitySupplierId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PropertyUtilitySupplierCrossRef(
    val propertyId: Long,
    val utilitySupplierId: Long
)