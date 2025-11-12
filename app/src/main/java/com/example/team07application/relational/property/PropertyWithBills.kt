package com.example.team07application.relational.property

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.team07application.bills.data.Bill
import com.example.team07application.properties.data.Property

data class PropertyWithBills(
    @Embedded val property: Property,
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
