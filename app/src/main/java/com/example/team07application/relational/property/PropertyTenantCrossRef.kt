package com.example.team07application.relational.property

import androidx.room.Entity
import androidx.room.ForeignKey
import com.example.team07application.properties.data.Property
import com.example.team07application.tenant.data.Tenant

@Entity(
    tableName = "property_tenant_cross_ref",
    primaryKeys = ["propertyId", "tenantId"],
    foreignKeys = [
        ForeignKey(
            entity = Property::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Tenant::class,
            parentColumns = ["id"],
            childColumns = ["tenantId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PropertyTenantCrossRef(
    val propertyId: Long,
    val tenantId: Long
)
