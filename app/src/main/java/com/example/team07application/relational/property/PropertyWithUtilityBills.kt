package com.example.team07application.relational.property

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.team07application.utilitybills.data.UtilityBill
import com.example.team07application.properties.data.Property

data class PropertyWithUtilityBills(
    @Embedded val property: Property,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = PropertyUtilityBillCrossRef::class,
            parentColumn = "propertyId",
            entityColumn = "billId"
        )
    )
    val utilityBills: List<UtilityBill>
)
