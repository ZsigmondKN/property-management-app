package com.example.team07application.relational.property

import androidx.room.Entity
import androidx.room.ForeignKey
import com.example.team07application.utilitybills.data.UtilityBill
import com.example.team07application.properties.data.Property

@Entity(
    tableName = "property_utility_bill_cross_ref",
    primaryKeys = ["propertyId", "billId"],
    foreignKeys = [
        ForeignKey(
            entity = Property::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UtilityBill::class,
            parentColumns = ["id"],
            childColumns = ["billId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PropertyUtilityBillCrossRef(
    val propertyId: Long,
    val billId: Long
)
