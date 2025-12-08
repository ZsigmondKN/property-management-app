package com.example.team07application.tenantbills.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import com.example.team07application.utilitybills.data.UtilityBill
import com.example.team07application.tenant.data.Tenant
import java.time.Instant

@Entity(
    tableName = "tenant_bills",
    primaryKeys = ["tenantId", "billId"],
    foreignKeys = [
        ForeignKey(
            entity = Tenant::class,
            parentColumns = ["id"],
            childColumns = ["tenantId"],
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
data class TenantBill(
    @ColumnInfo(name = "tenantId") val tenantId: Long,
    @ColumnInfo(name = "billId") val billId: Long,
    @ColumnInfo(name = "amount") val amount: Double,
    @ColumnInfo(name = "isPaid") val isPaid: Boolean,
    @ColumnInfo(name = "datePaid") val datePaid: Instant?,
    @ColumnInfo(name = "dueDate") val dueDate: Instant?
)
