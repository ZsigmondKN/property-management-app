package com.example.team07application.utilitybills.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(tableName = "utility_bills")
data class UtilityBill(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val propertyId: Long,
    val amount: Double,
    val utilitySupplierId: Long,
    val issueDate: Instant,
    val remindMeDate: Instant?,
    val imageAttachmentPath: String?,
    val notes: String? = null
)