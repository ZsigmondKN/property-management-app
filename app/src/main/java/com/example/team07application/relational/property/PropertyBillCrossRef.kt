package com.example.team07application.relational.property

import androidx.room.Entity
import androidx.room.ForeignKey
import com.example.team07application.bills.data.Bill
import com.example.team07application.properties.data.Property

@Entity(
    tableName = "property_bill_cross_ref",
    primaryKeys = ["propertyId", "billId"],
    foreignKeys = [
        ForeignKey(
            entity = Property::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Bill::class,
            parentColumns = ["id"],
            childColumns = ["billId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PropertyBillCrossRef(
    val propertyId: Long,
    val billId: Long
)
