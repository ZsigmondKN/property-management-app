package com.example.team07application.properties.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "properties")
data class Property (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val address: String,
    val postcode: String,
    val accessInstructions: String?,
    val imagePath: String?,
    val longitude: Double?, // Make these optional for now
    val latitude: Double?
)