package com.example.team07application

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.TypeConverters
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.team07application.utilitybills.data.UtilityBill
import com.example.team07application.utilitybills.data.UtilityBillDao
import com.example.team07application.properties.data.Property
import com.example.team07application.properties.data.PropertyDao
import com.example.team07application.tenantbills.data.TenantBill
import com.example.team07application.relational.property.PropertyUtilityBillCrossRef
import com.example.team07application.relational.property.PropertyTenantCrossRef
import com.example.team07application.relational.property.PropertyUtilitySupplierCrossRef
import com.example.team07application.tenant.data.Tenant
import com.example.team07application.tenant.data.TenantDao
import com.example.team07application.utils.DatabaseSeeder
import com.example.team07application.utils.DateConverters
import com.example.team07application.utilitysuppliers.data.UtilitySupplier
import com.example.team07application.utilitysuppliers.data.UtilitySupplierDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [
    Tenant::class,
    Property::class,
    UtilityBill::class,
    UtilitySupplier::class,
    PropertyTenantCrossRef::class,
    PropertyUtilityBillCrossRef::class,
    TenantBill::class,
    PropertyUtilitySupplierCrossRef::class],
    version = 13, exportSchema = false)
@TypeConverters(DateConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun tenantDao(): TenantDao
    abstract fun propertyDao(): PropertyDao
    abstract fun billDao(): UtilityBillDao
    abstract fun utilitySupplierDao(): UtilitySupplierDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                    }

                    // Manually check if the database is empty after a migration and seed it
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)

                        val cursor = db.query("SELECT COUNT(*) FROM properties")
                        cursor.moveToFirst()
                        val count = cursor.getInt(0)
                        cursor.close()

                        if (count == 0) {
                            CoroutineScope(Dispatchers.IO).launch {
                                try {
                                    INSTANCE?.let { database ->
                                        DatabaseSeeder().seed(database)
                                    } ?: Log.e("AppDatabase", "INSTANCE is null, cannot seed database")
                                } catch (e: Exception) {
                                    Log.e("AppDatabase", "Error seeding database", e)
                                }
                            }
                        }
                    }
                })
                .build()

                // Set INSTANCE before any database operations
                INSTANCE = instance
                instance
            }
        }
    }
}
