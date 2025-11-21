package com.example.team07application.utilitysuppliers.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "utility_suppliers")
data class UtilitySupplier (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val utilityType: String // E.g., Electricity, Water, Gas, Internet
)