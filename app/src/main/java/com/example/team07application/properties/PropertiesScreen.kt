package com.example.team07application.properties

import android.app.Application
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.team07application.AppDatabase
import com.example.team07application.LocalNavigator
import com.example.team07application.relational.property.PropertyWithTenants
import androidx.lifecycle.viewmodel.compose.viewModel

import kotlinx.coroutines.launch

class PropertiesViewModel(app: Application) : AndroidViewModel(app) {
    private val propertyDao = AppDatabase.getDatabase(app.applicationContext).propertyDao()

    var propertiesWithTenants = mutableStateOf<List<PropertyWithTenants>>(emptyList())
        private set

    init {
        loadProperties()
    }

    private fun loadProperties() {
        viewModelScope.launch {
            val props = propertyDao.getAllProperties()
            val list = props.mapNotNull { propertyDao.getPropertyWithTenants(it.id) }
            propertiesWithTenants.value = list
        }
    }
}

@Composable
fun PropertiesScreen(modifier: Modifier = Modifier) {
    val navigator = LocalNavigator.current

    val propertiesViewModel = viewModel<PropertiesViewModel>()
    val propertiesWithTenants = propertiesViewModel.propertiesWithTenants.value

    PropertiesList(
        propertiesWithTenants = propertiesWithTenants,
        onPropertyClick = {
            navigator.to(it.property.address) { padding ->
                val propertyViewModel = viewModel<PropertyViewModel>()

                PropertyScreen(
                    propertyWithTenants = it,
                    propertyViewModel = propertyViewModel,
                    propertyId = it.property.id,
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