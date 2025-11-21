package com.example.team07application.relational.bill

import androidx.room.Embedded
import androidx.room.Relation
import com.example.team07application.bills.data.Bill
import com.example.team07application.utilitysuppliers.data.UtilitySupplier

data class BillWithSupplier(
    @Embedded val bill: Bill,
    @Relation(
        parentColumn = "utilitySupplierId",
        entityColumn = "id"
    )
    val utilitySupplier: UtilitySupplier
)