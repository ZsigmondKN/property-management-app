package com.example.team07application.utils

import com.example.team07application.AppDatabase
import com.example.team07application.properties.data.Property
import com.example.team07application.relational.property.PropertyTenantCrossRef
import com.example.team07application.relational.property.PropertyBillCrossRef
import com.example.team07application.bills.data.Bill
import com.example.team07application.relational.bill.BillTenantCrossRef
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
        val property1 = Property(id = 1, address = "123 Fake St", postcode = "S3 4NA", accessInstructions = "Key under mat", imagePath = "/path/to/image1.jpg", directionsToProperty = "The property is located at the turn in the road with a slight elevation and a low stone wall.\n\nCommunal parking available.", latitude = null, longitude = null)
        val property2 = Property(id = 2, address = "456 Fake St", postcode = "S1 5BC", accessInstructions = "Key under mat", imagePath = "/path/to/image2.jpg", directionsToProperty = "The property is a the end of the road and the main entrance is at the back.\n\nPrivate parking available.", latitude = null, longitude = null)

        propertyDao.insert(property1)
        propertyDao.insert(property2)

        // Add utility supplier
        val supplier1 = UtilitySupplier(id = 1, name = "Power Company", utilityType = "Electricity")
        utilitySupplierDao.insert(supplier1)

        // Create a bill for property1 using the supplier's id
        val bill1 = Bill(id = 1, propertyId = 1, amount = 120.0, utilitySupplierId = 1, issueDate = Instant.parse("2025-11-01T00:00:00Z"), dueDate = Instant.parse("2025-11-15T00:00:00Z"))
        billDao.insert(bill1)
        billDao.insert(bill2)

        // Add supplier to property1
        propertyDao.addUtilitySupplierToProperty(PropertyUtilitySupplierCrossRef(propertyId = 1, utilitySupplierId = 1))

        // Associate tenants to property1
        propertyDao.addTenantToProperty(PropertyTenantCrossRef(propertyId = 1, tenantId = 1))
        propertyDao.addTenantToProperty(PropertyTenantCrossRef(propertyId = 1, tenantId = 2))

        // Associate bills to property1
        propertyDao.addBillToProperty(PropertyBillCrossRef(propertyId = 1, billId = 1))
        propertyDao.addBillToProperty(PropertyBillCrossRef(propertyId = 1, billId = 2))


        // Associate tenants to the bill (with shares)
        billDao.addTenantToBill(BillTenantCrossRef(tenantId = 1, billId = 1, share = 60.0, datePaid = null, isPaid = false))
        billDao.addTenantToBill(BillTenantCrossRef(tenantId = 2, billId = 1, share = 60.0, datePaid = null, isPaid = false))
    }
}
