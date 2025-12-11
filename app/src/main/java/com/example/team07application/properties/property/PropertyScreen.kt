package com.example.team07application.properties.property

import android.net.Uri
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.team07application.R
import com.example.team07application.LocalNavigator
import com.example.team07application.properties.data.Property
import com.example.team07application.tenant.data.Tenant

import com.example.team07application.properties.components.SelectImage
import com.example.team07application.properties.components.UriImage

@Composable
fun PropertyScreen(
    propertyId: Long,
    propertyViewModel: PropertyViewModel,
    modifier: Modifier = Modifier,
) {
    val navigator = LocalNavigator.current
    val isEditing = propertyViewModel.isEditing
    val deleteWarning = propertyViewModel.deleteWarning
    val editableProperty = propertyViewModel.editableProperty
    val editableTenants = propertyViewModel.editableTenants

    LaunchedEffect(propertyId) {
        propertyViewModel.loadPropertyDetails(propertyId)
    }

    // Register top button when this composable composes, and clear on dispose
    LaunchedEffect(isEditing) {
        navigator.updateTopButton(
            topButtons = {
                IconButton(
                    onClick = { propertyViewModel.switchEditState() }
                ) {
                    if (isEditing) Icon(Icons.Default.Cancel, contentDescription = "Cancel")
                    else Icon(Icons.Filled.Edit, contentDescription = "Edit")
                }
                IconButton(
                    onClick = { propertyViewModel.switchDeleteWarningState() }
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Property")
                }
            }
        )
    }

    if (editableProperty != null) {
        if (deleteWarning) {
            PropertyDeleteWarning(
                property = editableProperty,
                propertyViewModel = propertyViewModel,
                onDeleteConfirmed = {
                    propertyViewModel.deleteProperty(propertyId)
                    propertyViewModel.switchDeleteWarningState()
                    navigator.pop()
                }
            )
        }
        Box(modifier = modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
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
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        if (isEditing) {
            Card {
                Column(Modifier.padding(16.dp).fillMaxWidth()) {
                    PropertyAddress(property, onUpdateProperty)
                }
            }
        }

        Card {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .height(180.dp)
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                PropertyInfo(
                    property = property,
                    onUpdateProperty = onUpdateProperty,
                    modifier = Modifier.weight(0.4f),
                    isEditing = isEditing
                )
                Spacer(modifier = Modifier.width(16.dp))
                PropertyPicture(
                    property = property,
                    modifier = Modifier.weight(0.6f),
                    onUpdateProperty = onUpdateProperty,
                    isEditing = isEditing
                )
            }
        }

        PropertyAccessInstructions(property, onUpdateProperty, isEditing)
        PropertyTenantsList(tenantList, isEditing, onUpdateTenant, onRemoveTenant, onAddTenant)
    }
}

@Composable
fun PropertyAddress(
    property: Property,
    onUpdateProperty: (Property) -> Unit
) {
    TextInput(
        label = "Address",
        text = property.address,
        onChange = { onUpdateProperty(property.copy(address = it)) }
    )
}

@Composable
fun PropertyInfo(
    property: Property,
    onUpdateProperty: (Property) -> Unit,
    modifier: Modifier = Modifier,
    isEditing: Boolean
) {
    Column(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            PropertyPostcode(property, onUpdateProperty, isEditing)
        }
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { /* Handle click */ },
            contentPadding = PaddingValues(horizontal = 16.dp),
            content = {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    modifier = Modifier.size(18.dp),
                    contentDescription = "Directions to Property"
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text("Directions")
            }
        )
    }
}

@Composable
fun PropertyPicture(
    property: Property,
    modifier: Modifier = Modifier,
    onUpdateProperty: (Property) -> Unit,
    isEditing: Boolean
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        val uri = property.imagePath?.let { Uri.parse(it) }
        if (isEditing) {
            SelectImage(
                originalUri = uri,
                onImageSelected = { newPath ->
                    onUpdateProperty(property.copy(imagePath = newPath))
                }
            )
        } else {
            if (uri != null) {
                UriImage(
                    uri = uri,
                    contentDescription = "Property picture",
                    modifier = Modifier.fillMaxHeight()
                        .clip(MaterialTheme.shapes.medium)
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.property_picture_placeholder),
                    contentDescription = "Property picture",
                    modifier = Modifier.fillMaxHeight()
                        .clip(MaterialTheme.shapes.medium)
                )
            }
        }
    }
}

@Composable
fun PropertyPostcode(
    property: Property,
    onUpdateProperty: (Property) -> Unit,
    isEditing: Boolean
) {
    Title("Postcode")
    if (isEditing) {
        TextInput(
            label = "Postcode",
            text = property.postcode,
            onChange = { onUpdateProperty(property.copy(postcode = it)) }
        )
    } else {
        Text(property.postcode, fontSize = 20.sp)
    }
}

@Composable
fun PropertyAccessInstructions(
    property: Property,
    onUpdateProperty: (Property) -> Unit,
    isEditing: Boolean,
) {
    val accessInstructions = property.accessInstructions
    if (accessInstructions.isNullOrBlank() && !isEditing) return

        Card {
            Column(Modifier.padding(16.dp).fillMaxWidth()) {
                Title("Property Access Instructions")
                if (!accessInstructions.isNullOrBlank()) {
                    if (isEditing) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onUpdateProperty(property.copy(accessInstructions = "")) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Remove Access Instructions",
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            TextInput(
                                label = "Access Instructions",
                                text = property.accessInstructions,
                                onChange = { onUpdateProperty(property.copy(accessInstructions = it)) }
                            )
                        }
                    } else {
                        Text(property.accessInstructions)
                    }
                }

                if (accessInstructions.isNullOrBlank() && isEditing) {
                    Button(
                        onClick = { onUpdateProperty(property.copy(accessInstructions = "New instruction")) }
                    ) {
                        Text("Add Access Instruction")
                    }
                }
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
    if (tenants.isEmpty() && !isEditing) return

    Card {
        Column(Modifier.padding(16.dp).fillMaxWidth()) {
            Title("Tenants")
            tenants.forEachIndexed { index, tenant ->
                if (isEditing) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onRemoveTenant(index) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Remove Tenant",
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        TextInput(
                            label = "Tenant ${index + 1}",
                            text = tenant.name,
                            onChange = { onUpdateTenant(index, tenant.copy(name = it)) }
                        )
                    }
                } else {
                    Text(tenant.name)
                }
            }
            if (isEditing && tenants.size < maxItemsCount) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onAddTenant) {
                    Text("Add Tenant")
                }
            }
        }
    }
}

@Composable
fun Title(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 8.dp)
    )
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

@Composable
fun PropertyDeleteWarning(
    property: Property,
    propertyViewModel: PropertyViewModel,
    onDeleteConfirmed: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { propertyViewModel.switchDeleteWarningState() },
        title = { Text("Confirm Deletion of Property") },
        text = {
            Column {
                Text("Are you sure about deleting the following property? This action is permanent!")
                Text("${property.address}, ${property.postcode}.", fontWeight = FontWeight.Bold)
            }
        },
        confirmButton = {
            TextButton(onClick = onDeleteConfirmed) {
                Text(
                    text = "Delete Property",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = { propertyViewModel.switchDeleteWarningState() }) {
                Text("Cancel")
            }
        }
    )
}