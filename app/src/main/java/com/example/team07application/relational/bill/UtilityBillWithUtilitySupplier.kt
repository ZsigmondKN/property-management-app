package com.example.team07application.relational.bill

import androidx.room.Embedded
import androidx.room.Relation
import com.example.team07application.utilitybills.data.UtilityBill
import com.example.team07application.utilitysuppliers.data.UtilitySupplier

data class UtilityBillWithUtilitySupplier(
    @Embedded val bill: UtilityBill,
    @Relation(
        parentColumn = "utilitySupplierId",
        entityColumn = "id"
    )
    val utilitySupplier: UtilitySupplier
)