package com.example.team07application.properties

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.team07application.AppDatabase
import com.example.team07application.LocalNavigator
import com.example.team07application.relational.property.PropertyWithTenants

@Composable
fun PropertiesScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    var propertiesWithTenants by remember { mutableStateOf<List<PropertyWithTenants>>(emptyList()) }

    val propertyDao = AppDatabase.getDatabase(context).propertyDao()
    val tenantDao = AppDatabase.getDatabase(context).tenantDao()
    val utilitySupplierDao = AppDatabase.getDatabase(context).utilitySupplierDao()
    // This is an example of calling the DAO to access the database.
    // We will replace this with a ViewModel later.
    // TODO: Remove me
    LaunchedEffect(Unit) {
        val db = AppDatabase.getDatabase(context)
        val props = db.propertyDao().getAllProperties()
        // For each property, load its tenants relation.
        // mapNotNull to skip any missing relations.
        val list = props.mapNotNull { prop ->
            db.propertyDao().getPropertyWithTenants(prop.id)
        }
        propertiesWithTenants = list
    }

    PropertiesList(
        propertiesWithTenants = propertiesWithTenants,
        onPropertyClick = {
            navigator.to(it.property.address) { padding ->
                val propertyViewModel = remember(it.property.id) {
                    PropertyViewModel(
                        propertyDao = propertyDao,
                        tenantDao = tenantDao,
                        utilitySupplierDao = utilitySupplierDao,
                        it.property.id)
                }

                PropertyScreen(
                    propertyWithTenants = it,
                    propertyViewModel = propertyViewModel,
                    modifier = Modifier.padding(padding)
                )
            }
        },
        modifier = modifier
    )

}

@Composable
fun PropertiesList(
    propertiesWithTenants: List<PropertyWithTenants>,
    onPropertyClick: (PropertyWithTenants) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        if (propertiesWithTenants.isEmpty()) {
            item {
                Text(text = "No properties found", modifier = Modifier.padding(16.dp))
            }
        } else {
            items(propertiesWithTenants) { pwt ->
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp,10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    onClick = { onPropertyClick(pwt) },
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = pwt.property.address)

                        if (pwt.tenants.isEmpty()) {
                            Text(text = "No tenants", modifier = Modifier.padding(top = 4.dp))
                        } else {
                            // list tenant names under the property
                            pwt.tenants.forEach { tenant ->
                                Text(
                                    text = "- ${tenant.name}",
                                    modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }
        }
    }
}