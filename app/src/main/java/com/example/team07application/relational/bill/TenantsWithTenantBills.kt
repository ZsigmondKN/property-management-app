package com.example.team07application.relational.bill

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.team07application.tenant.data.Tenant
import com.example.team07application.tenantbills.data.TenantBill

data class TenantWithTenantBills (
    @Embedded val tenant: Tenant,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = TenantBill::class,
            parentColumn = "tenantId",
            entityColumn = "tenantBillId"
        )
    )
    val tenantBills: List<TenantBill>
)