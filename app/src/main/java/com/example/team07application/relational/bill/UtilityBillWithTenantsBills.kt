package com.example.team07application.relational.bill

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.team07application.utilitybills.data.UtilityBill
import com.example.team07application.tenant.data.Tenant
import com.example.team07application.tenantbills.data.TenantBill
import com.example.team07application.utilitysuppliers.data.UtilitySupplier

data class UtilityBillWithTenantsBills(
    @Embedded val bill: UtilityBill,

    @Relation(
        parentColumn = "utilitySupplierId",
        entityColumn = "id"
    )
    val utilitySupplier: UtilitySupplier,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = TenantBill::class,
            parentColumn = "billId",
            entityColumn = "tenantId"
        )
    )
    val tenants: List<Tenant>,
    @Relation(
        parentColumn = "id",
        entityColumn = "billId"
    )
    val tenantBills: List<TenantBill>
) {
    // Helper property to check if all tenant shares are paid without making additional DAO calls
    val isPaid: Boolean
        get() = tenantBills.isNotEmpty() && tenantBills.all { it.isPaid }
}
