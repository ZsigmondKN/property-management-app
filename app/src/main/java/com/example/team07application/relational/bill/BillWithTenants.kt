package com.example.team07application.relational.bill

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.team07application.bills.data.Bill
import com.example.team07application.tenant.data.Tenant

data class BillWithTenants(
    @Embedded val bill: Bill,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = BillTenantCrossRef::class,
            parentColumn = "billId",
            entityColumn = "tenantId"
        )
    )
    val tenants: List<Tenant>,
    @Relation(
        parentColumn = "id",
        entityColumn = "billId"
    )
    val tenantShares: List<BillTenantCrossRef>
) {
    // Helper property to check if all tenant shares are paid without making additional DAO calls
    val isPaid: Boolean
        get() = tenantShares.isNotEmpty() && tenantShares.all { it.isPaid }
}
