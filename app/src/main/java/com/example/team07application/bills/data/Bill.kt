package com.example.team07application.bills.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import com.example.team07application.utilitysuppliers.data.UtilitySupplier
import java.time.Instant

@Entity(
    tableName = "bills",
    foreignKeys = [ForeignKey(
        entity = UtilitySupplier::class,
        parentColumns = ["id"],
        childColumns = ["utilitySupplierId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Bill(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val propertyId: Long,
    val amount: Double,
    val utilitySupplierId: Long,
    val issueDate: Instant,
    val dueDate: Instant
)