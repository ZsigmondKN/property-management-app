package com.example.team07application.relational.bill

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import com.example.team07application.bills.data.Bill
import com.example.team07application.tenant.data.Tenant
import java.time.Instant

@Entity(
    tableName = "tenant_bill_cross_ref",
    primaryKeys = ["tenantId", "billId"],
    foreignKeys = [
        ForeignKey(
            entity = Tenant::class,
            parentColumns = ["id"],
            childColumns = ["tenantId"]
        ),
        ForeignKey(
            entity = Bill::class,
            parentColumns = ["id"],
            childColumns = ["billId"]
        )
    ]
)
data class BillTenantCrossRef(
    val tenantId: Long,
    val billId: Long,
    val share: Double,
    val isPaid: Boolean,
    @ColumnInfo(name = "date_paid") val datePaid: Instant?
)