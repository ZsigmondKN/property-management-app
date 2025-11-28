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
        val property1 = Property(id = 1, address = "123 Fake St", postcode = "S3 4NA", accessInstructions = "Key under mat", imagePath = "/path/to/image1.jpg", latitude = null, longitude = null)
        val property2 = Property(id = 2, address = "456 Fake St", postcode = "S1 5BC", accessInstructions = "Key under mat", imagePath = "/path/to/image2.jpg", latitude = null, longitude = null)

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
        billDao.insert(bill1)

        // Add supplier to property1
        propertyDao.addUtilitySupplierToProperty(PropertyUtilitySupplierCrossRef(propertyId = 1, utilitySupplierId = 1))

        // Associate tenants to property1
        propertyDao.addTenantToProperty(PropertyTenantCrossRef(propertyId = 1, tenantId = 1))
        propertyDao.addTenantToProperty(PropertyTenantCrossRef(propertyId = 1, tenantId = 2))

        // Associate bill1 to property1
        propertyDao.addBillToProperty(PropertyUtilityBillCrossRef(propertyId = 1, billId = 1))

        // Associate tenants to the bill (with amounts)
        billDao.addTenantToBill(TenantBill(tenantId = 1, billId = 1, amount = 60.0, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-12-14T00:00:00Z")))
        billDao.addTenantToBill(TenantBill(tenantId = 2, billId = 1, amount = 60.0, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-11-23T00:00:00Z")))

        val bill2 = UtilityBill(id = 2, propertyId = 1, amount = 50.0, utilitySupplierId = 2, issueDate = Instant.parse("2025-10-01T00:00:00Z"), remindMeDate = Instant.parse("2025-10-15T00:00:00Z"), imageAttachmentPath = null)
        billDao.insert(bill2)
        propertyDao.addUtilitySupplierToProperty(PropertyUtilitySupplierCrossRef(propertyId = 1, utilitySupplierId = 2))
        propertyDao.addBillToProperty(PropertyUtilityBillCrossRef(propertyId = 1, billId = 2))
        billDao.addTenantToBill(TenantBill(tenantId = 1, billId = 2, amount = 25.0, datePaid = Instant.parse("2025-10-10T00:00:00Z"), isPaid = true, dueDate = Instant.parse("2025-10-20T00:00:00Z")))
        billDao.addTenantToBill(TenantBill(tenantId = 2, billId = 2, amount = 25.0, datePaid = Instant.parse("2025-10-12T00:00:00Z"), isPaid = true, dueDate = Instant.parse("2025-10-20T00:00:00Z")))

        val bill3 = UtilityBill(id = 3, propertyId = 1, amount = 80.0, utilitySupplierId = 3, issueDate = Instant.parse("2025-09-01T00:00:00Z"), remindMeDate = Instant.parse("2025-09-10T00:00:00Z"), imageAttachmentPath = null)
        billDao.insert(bill3)
        propertyDao.addUtilitySupplierToProperty(PropertyUtilitySupplierCrossRef(propertyId = 1, utilitySupplierId = 3))
        propertyDao.addBillToProperty(PropertyUtilityBillCrossRef(propertyId = 1, billId = 3))
        billDao.addTenantToBill(TenantBill(tenantId = 1, billId = 3, amount = 40.0, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-09-30T00:00:00Z")))
        billDao.addTenantToBill(TenantBill(tenantId = 2, billId = 3, amount = 40.0, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-09-30T00:00:00Z")))

        val bill4 = UtilityBill(id = 4, propertyId = 1, amount = 40.0, utilitySupplierId = 4, issueDate = Instant.parse("2025-11-20T00:00:00Z"), remindMeDate = Instant.parse("2025-12-01T00:00:00Z"), imageAttachmentPath = null)
        billDao.insert(bill4)
        propertyDao.addUtilitySupplierToProperty(PropertyUtilitySupplierCrossRef(propertyId = 1, utilitySupplierId = 4))
        propertyDao.addBillToProperty(PropertyUtilityBillCrossRef(propertyId = 1, billId = 4))
        billDao.addTenantToBill(TenantBill(tenantId = 1, billId = 4, amount = 20.0, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-12-20T00:00:00Z")))
        billDao.addTenantToBill(TenantBill(tenantId = 2, billId = 4, amount = 20.0, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-12-20T00:00:00Z")))

        propertyDao.addTenantToProperty(PropertyTenantCrossRef(propertyId = 2, tenantId = 3))

        val bill5 = UtilityBill(id = 5, propertyId = 2, amount = 150.0, utilitySupplierId = 1, issueDate = Instant.parse("2025-08-01T00:00:00Z"), remindMeDate = Instant.parse("2025-08-15T00:00:00Z"), imageAttachmentPath = null)
        billDao.insert(bill5)
        propertyDao.addUtilitySupplierToProperty(PropertyUtilitySupplierCrossRef(propertyId = 2, utilitySupplierId = 1))
        propertyDao.addBillToProperty(PropertyUtilityBillCrossRef(propertyId = 2, billId = 5))
        billDao.addTenantToBill(TenantBill(tenantId = 3, billId = 5, amount = 150.0, datePaid = Instant.parse("2025-09-05T00:00:00Z"), isPaid = true, dueDate = Instant.parse("2025-08-30T00:00:00Z")))


        val bill6 = UtilityBill(id = 6, propertyId = 2, amount = 45.0, utilitySupplierId = 2, issueDate = Instant.parse("2025-11-25T00:00:00Z"), remindMeDate = Instant.parse("2025-11-26T00:00:00Z"), imageAttachmentPath = null)
        billDao.insert(bill6)
        propertyDao.addUtilitySupplierToProperty(PropertyUtilitySupplierCrossRef(propertyId = 2, utilitySupplierId = 2))
        propertyDao.addBillToProperty(PropertyUtilityBillCrossRef(propertyId = 2, billId = 6))
        billDao.addTenantToBill(TenantBill(tenantId = 3, billId = 6, amount = 45.0, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-12-10T00:00:00Z")))

        val bill7 = UtilityBill(id = 7, propertyId = 2, amount = 75.0, utilitySupplierId = 3, issueDate = Instant.parse("2025-07-01T00:00:00Z"), remindMeDate = Instant.parse("2025-07-05T00:00:00Z"), imageAttachmentPath = null)
        billDao.insert(bill7)
        propertyDao.addUtilitySupplierToProperty(PropertyUtilitySupplierCrossRef(propertyId = 2, utilitySupplierId = 3))
        propertyDao.addBillToProperty(PropertyUtilityBillCrossRef(propertyId = 2, billId = 7))
        billDao.addTenantToBill(TenantBill(tenantId = 3, billId = 7, amount = 75.0, datePaid = Instant.parse("2025-07-01T00:00:00Z"), isPaid = true, dueDate = Instant.parse("2025-07-30T00:00:00Z")))

        val bill8 = UtilityBill(id = 8, propertyId = 2, amount = 200.0, utilitySupplierId = 4, issueDate = Instant.parse("2025-05-01T00:00:00Z"), remindMeDate = Instant.parse("2025-05-15T00:00:00Z"), imageAttachmentPath = null)
        billDao.insert(bill8)
        propertyDao.addUtilitySupplierToProperty(PropertyUtilitySupplierCrossRef(propertyId = 2, utilitySupplierId = 4))
        propertyDao.addBillToProperty(PropertyUtilityBillCrossRef(propertyId = 2, billId = 8))
        billDao.addTenantToBill(TenantBill(tenantId = 3, billId = 8, amount = 200.0, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-06-01T00:00:00Z")))

        val bill9 = UtilityBill(id = 9, propertyId = 1, amount = 110.0, utilitySupplierId = 1, issueDate = Instant.parse("2024-12-01T00:00:00Z"), remindMeDate = Instant.parse("2024-12-10T00:00:00Z"), imageAttachmentPath = null)
        billDao.insert(bill9)
        propertyDao.addBillToProperty(PropertyUtilityBillCrossRef(propertyId = 1, billId = 9))
        billDao.addTenantToBill(TenantBill(tenantId = 1, billId = 9, amount = 55.0, datePaid = Instant.parse("2024-12-20T00:00:00Z"), isPaid = true, dueDate = Instant.parse("2024-12-30T00:00:00Z")))
        billDao.addTenantToBill(TenantBill(tenantId = 2, billId = 9, amount = 55.0, datePaid = Instant.parse("2024-12-21T00:00:00Z"), isPaid = true, dueDate = Instant.parse("2024-12-30T00:00:00Z")))

        val bill10 = UtilityBill(id = 10, propertyId = 1, amount = 55.0, utilitySupplierId = 2, issueDate = Instant.parse("2025-11-27T00:00:00Z"), remindMeDate = Instant.parse("2025-12-05T00:00:00Z"), imageAttachmentPath = null)
        billDao.insert(bill10)
        propertyDao.addBillToProperty(PropertyUtilityBillCrossRef(propertyId = 1, billId = 10))
        billDao.addTenantToBill(TenantBill(tenantId = 1, billId = 10, amount = 27.5, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-12-27T00:00:00Z")))
        billDao.addTenantToBill(TenantBill(tenantId = 2, billId = 10, amount = 27.5, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-12-27T00:00:00Z")))

        val bill11 = UtilityBill(id = 11, propertyId = 1, amount = 90.0, utilitySupplierId = 3, issueDate = Instant.parse("2025-10-15T00:00:00Z"), remindMeDate = Instant.parse("2025-10-25T00:00:00Z"), imageAttachmentPath = null)
        billDao.insert(bill11)
        propertyDao.addBillToProperty(PropertyUtilityBillCrossRef(propertyId = 1, billId = 11))
        billDao.addTenantToBill(TenantBill(tenantId = 1, billId = 11, amount = 45.0, datePaid = Instant.parse("2025-10-20T00:00:00Z"), isPaid = true, dueDate = Instant.parse("2025-11-15T00:00:00Z")))
        billDao.addTenantToBill(TenantBill(tenantId = 2, billId = 11, amount = 45.0, datePaid = null, isPaid = false, dueDate = Instant.parse("2025-11-15T00:00:00Z")))
    }
}