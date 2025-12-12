package com.example.team07application.utils

import com.example.team07application.AppDatabase
import com.example.team07application.properties.data.Property
import com.example.team07application.relational.property.PropertyTenantCrossRef
import com.example.team07application.relational.property.PropertyUtilityBillCrossRef
import com.example.team07application.utilitybills.data.UtilityBill
import com.example.team07application.tenantbills.data.TenantBill
import com.example.team07application.relational.property.PropertyUtilitySupplierCrossRef
import com.example.team07application.tenant.data.Tenant
import com.example.team07application.utilitysuppliers.data.UtilitySupplier
import java.time.Instant

/**
 * This file fills the database with a bunch of dummy data for testing
 * The data here is just vibe coded slop
 */
class DatabaseSeeder {
    suspend fun seed(appDatabase: AppDatabase) {
        val propertyDao = appDatabase.propertyDao()
        val tenantDao = appDatabase.tenantDao()
        val billDao = appDatabase.billDao()
        val utilitySupplierDao = appDatabase.utilitySupplierDao()

        // Add tenants
        val tenant1 = Tenant(id = 1, name="John Smith", email = "john.smith@example.com", phoneNumber = "123-456-7890")
        val tenant2 = Tenant(id = 2, name = "Jane Doe", email = "jane.doe@example.com", phoneNumber = "098-765-4321")
        val tenant3 = Tenant(id = 3, name = "Liam Gallagher", email = "liam.gallagher@example.com", phoneNumber = "555-555-5555")
        tenantDao.insert(tenant1)
        tenantDao.insert(tenant2)
        tenantDao.insert(tenant3)

        // Add properties
        val property1 = Property(id = 1, address = "123 Fake St", postcode = "S3 4NA", accessInstructions = "Key under mat", imagePath = null, latitude = 53.3816739, longitude = -1.4820848)
        val property2 = Property(id = 2, address = "456 Fake St", postcode = "S1 5BC", accessInstructions = null, imagePath = null, latitude = null, longitude = null)

        propertyDao.insert(property1)
        propertyDao.insert(property2)

        // Add utility suppliers
        val supplier1 = UtilitySupplier(id = 1, name = "Power Company", utilityType = "Electricity")
        val supplier2 = UtilitySupplier(id = 2, name = "Water Company", utilityType = "Water")
        val supplier3 = UtilitySupplier(id = 3, name = "Gas Company", utilityType = "Gas")
        val supplier4 = UtilitySupplier(id = 4, name = "Internet Provider", utilityType = "Internet")
        utilitySupplierDao.insert(supplier1)
        utilitySupplierDao.insert(supplier2)
        utilitySupplierDao.insert(supplier3)
        utilitySupplierDao.insert(supplier4)

        // Create a bill for property1 using the supplier's id
        val bill1 = UtilityBill(id = 1, propertyId = 1, amount = 120.0, utilitySupplierId = 1, issueDate = Instant.parse("2025-11-01T00:00:00Z"), remindMeDate = Instant.parse("2025-11-15T00:00:00Z"), imageAttachmentPath = null)
        val bill2 = UtilityBill(id = 2, propertyId = 1, amount = 350.0, utilitySupplierId = 2, issueDate = Instant.parse("2025-11-01T00:00:00Z"), remindMeDate = Instant.parse("2025-11-15T00:00:00Z"), imageAttachmentPath = null)
        val bill3 = UtilityBill(id = 3, propertyId = 2, amount = 100.0, utilitySupplierId = 3, issueDate = Instant.parse("2025-11-01T00:00:00Z"), remindMeDate = Instant.parse("2025-11-15T00:00:00Z"), imageAttachmentPath = null)
        billDao.insert(bill1)
        billDao.insert(bill2)
        billDao.insert(bill3)

        // Add supplier to property1
        propertyDao.addUtilitySupplierToProperty(PropertyUtilitySupplierCrossRef(propertyId = 1, utilitySupplierId = 1))
        propertyDao.addUtilitySupplierToProperty(PropertyUtilitySupplierCrossRef(propertyId = 1, utilitySupplierId = 2))
        propertyDao.addUtilitySupplierToProperty(PropertyUtilitySupplierCrossRef(propertyId = 2, utilitySupplierId = 3))

        // Associate tenants to property1
        propertyDao.addTenantToProperty(PropertyTenantCrossRef(propertyId = 1, tenantId = 1))
        propertyDao.addTenantToProperty(PropertyTenantCrossRef(propertyId = 1, tenantId = 2))
        propertyDao.addTenantToProperty(PropertyTenantCrossRef(propertyId = 2, tenantId = 3))

        // Associate bill1 to property1
        propertyDao.addBillToProperty(PropertyUtilityBillCrossRef(propertyId = 1, billId = 1))
        propertyDao.addBillToProperty(PropertyUtilityBillCrossRef(propertyId = 1, billId = 2))
        propertyDao.addBillToProperty(PropertyUtilityBillCrossRef(propertyId = 2, billId = 3))

        // Associate tenants to the bill (with amounts)
        billDao.addTenantToBill(TenantBill(tenantId = 1, billId = 1, amount = 60.0, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-12-14T00:00:00Z")))
        billDao.addTenantToBill(TenantBill(tenantId = 1, billId = 2, amount = 175.0, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-12-23T00:00:00Z")))
        billDao.addTenantToBill(TenantBill(tenantId = 2, billId = 1, amount = 60.0, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-12-14T00:00:00Z")))
        billDao.addTenantToBill(TenantBill(tenantId = 2, billId = 2, amount = 175.0, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-12-23T00:00:00Z")))
        billDao.addTenantToBill(TenantBill(tenantId = 3, billId = 3, amount = 100.0, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-11-15T00:00:00Z")))

    }
}
