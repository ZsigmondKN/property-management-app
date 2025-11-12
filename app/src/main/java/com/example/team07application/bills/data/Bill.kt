package com.example.team07application.bills.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(tableName = "bills")
data class Bill(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val propertyId: Long,
    val amount: Double,
    val utilityType: String,
    val utilitySupplier: String,
    val issueDate: Instant,
    val dueDate: Instant
)