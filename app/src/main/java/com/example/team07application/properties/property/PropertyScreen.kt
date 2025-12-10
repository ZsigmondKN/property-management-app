package com.example.team07application.properties.property

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.team07application.R
import com.example.team07application.LocalNavigator
import com.example.team07application.properties.data.Property
import com.example.team07application.tenant.data.Tenant

@Composable
fun PropertyScreen(
    propertyId: Long,
    propertyViewModel: PropertyViewModel,
    modifier: Modifier = Modifier,
) {
    val navigator = LocalNavigator.current
    val isEditing = propertyViewModel.isEditing
    val editableProperty = propertyViewModel.editableProperty
    val editableTenants = propertyViewModel.editableTenants

    LaunchedEffect(propertyId) {
        propertyViewModel.loadPropertyDetails(propertyId)
    }

    // Register top button when this composable composes, and clear on dispose
    LaunchedEffect(isEditing) {
        navigator.updateTopButton(
            topButtonIcon = {
                if (isEditing) Icon(Icons.Default.Cancel, contentDescription = "Cancel")
                else Icon(Icons.Filled.Edit, contentDescription = "Edit")
            },
            topButtonAction = { propertyViewModel.switchEditState() }
        )
    }

    if (editableProperty != null) {
        Box(modifier = modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                PropertyDetails(
                    property = editableProperty,
                    tenantList = editableTenants,
                    isEditing = isEditing,
                    onUpdateProperty = propertyViewModel::updateEditableProperty,
                    onUpdateTenant = propertyViewModel::updateEditableTenant,
                    onRemoveTenant = propertyViewModel::removeEditableTenant,
                    onAddTenant = propertyViewModel::addEditableTenant
                )
            }
            if (isEditing) {
                FloatingActionButton(
                    onClick = {
                        propertyViewModel.syncAll(
                            propertyId = propertyId,
                            newProperty = editableProperty,
                            newTenantList = editableTenants.toList()
                        )
                    },
                    modifier = Modifier
                        .padding(24.dp)
                        .align(Alignment.BottomEnd),
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Save")
                }
            }
        }
    }
}

@Composable
fun PropertyDetails(
    property: Property,
    tenantList: List<Tenant>,
    isEditing: Boolean,
    onUpdateProperty: (Property) -> Unit,
    onUpdateTenant: (Int, Tenant) -> Unit,
    onRemoveTenant: (Int) -> Unit,
    onAddTenant: () -> Unit
) {
    Column(
        modifier = Modifier.padding(20.dp)
    ) {
        PropertyAddress(property, onUpdateProperty, isEditing)

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.height(160.dp)
        ) {
            PropertyInfo(
                property = property,
                onUpdateProperty = onUpdateProperty,
                modifier = Modifier.weight(0.4f),
                isEditing = isEditing
            )
            PropertyPicture(modifier = Modifier.weight(0.6f))
        }

        Spacer(modifier = Modifier.height(20.dp))

        PropertyAccessInstructions(property, onUpdateProperty, isEditing)
        PropertyTenantsList(tenantList, isEditing, onUpdateTenant, onRemoveTenant, onAddTenant)
    }
}

@Composable
fun PropertyAddress(
    property: Property,
    onUpdateProperty: (Property) -> Unit,
    isEditing: Boolean
) {
    if (isEditing) {
        TextInput(
            label = "Address",
            text = property.address,
            onChange = { onUpdateProperty(property.copy(address = it)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun PropertyInfo(
    property: Property,
    onUpdateProperty: (Property) -> Unit,
    modifier: Modifier = Modifier,
    isEditing: Boolean
) {
    Column(
        modifier = modifier.fillMaxHeight()
    ) {
        PropertyPostcode(property, onUpdateProperty, isEditing)
        Spacer(modifier = Modifier.height(5.dp))
        Button(
            onClick = { /* Handle click */ },
            contentPadding = PaddingValues(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            content = {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Location"
                )
                Text("Map")
            }
        )
    }
}

@Composable
fun PropertyPicture(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.property_picture_01),
        contentDescription = "Property picture",
        modifier = modifier.fillMaxSize()
    )
}

@Composable
fun PropertyPostcode(
    property: Property,
    onUpdateProperty: (Property) -> Unit,
    isEditing: Boolean
) {
    Text(text = "Postcode", textDecoration = TextDecoration.Underline)
    if (isEditing) {
        TextInput(
            label = "Postcode",
            text = property.postcode,
            onChange = { onUpdateProperty(property.copy(postcode = it)) }
        )
    } else {
        Text(property.postcode, fontSize = 20.sp, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
fun PropertyAccessInstructions(
    property: Property,
    onUpdateProperty: (Property) -> Unit,
    isEditing: Boolean,
) {
    val accessInstructions = property.accessInstructions
    if (!accessInstructions.isNullOrBlank()) {
        Text(text = "Property Access Instructions", textDecoration = TextDecoration.Underline)
        if (isEditing) {
            Row {
                TextInput(
                    label = "Access Instructions",
                    text = property.accessInstructions,
                    onChange = { onUpdateProperty(property.copy(accessInstructions = it)) }
                )
                IconButton(
                    onClick = { onUpdateProperty(property.copy(accessInstructions = "")) }
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Tenant")
                }
            }
        } else {
            Text(property.accessInstructions)
        }
    } else if (isEditing) {
        Button(
            onClick = { onUpdateProperty(property.copy(accessInstructions = "New instruction")) }
        ) {
            Text("Add Access Instruction")
        }
    }
}

@Composable
fun PropertyTenantsList(
    tenants: List<Tenant>,
    isEditing: Boolean,
    onUpdateTenant: (Int, Tenant) -> Unit,
    onRemoveTenant: (Int) -> Unit,
    onAddTenant: () -> Unit,
    maxItemsCount: Int = 3
) {
    if (tenants.isNotEmpty()) {
        Text(text = "Tenants:", textDecoration = TextDecoration.Underline)
        tenants.forEachIndexed { index, tenant ->
            if (isEditing) {
                Row {
                    TextInput(
                        label = "Tenant ${index + 1}",
                        text = tenant.name,
                        onChange = { onUpdateTenant(index, tenant.copy(name = it)) }
                    )
                    IconButton(
                        onClick = { onRemoveTenant(index) }
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Tenant")
                    }
                }
            } else {
                Text(tenant.name)
            }
        }
    }
    if (isEditing && tenants.size < maxItemsCount) {
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onAddTenant) {
            Text("Add Tenant")
        }
    }
}

@Composable
fun TextInput(modifier: Modifier = Modifier, label: String, text: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = text,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = modifier
    )
}