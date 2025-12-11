package com.example.team07application.properties.property

import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.team07application.LocalNavigator
import com.example.team07application.R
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
    val deleteWarning = propertyViewModel.deleteWarning
    val noMapAlert = propertyViewModel.noMapAlert
    val editableProperty = propertyViewModel.editableProperty
    val editableTenants = propertyViewModel.editableTenants
    val tenantsMarkedForDeletion = remember { mutableStateListOf<Long>() }

    LaunchedEffect(propertyId) {
        propertyViewModel.loadPropertyDetails(propertyId)
    }

    // Register top button when this composable composes, and clear on dispose
    LaunchedEffect(isEditing) {
        if (!isEditing) {
            tenantsMarkedForDeletion.clear()
        }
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
        if (noMapAlert) {
            NoMapDataAlert(
                onDismiss = { propertyViewModel.switchShowNoMapAlert() }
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
                    propertyViewModel = propertyViewModel,
                    tenantList = editableTenants,
                    isEditing = isEditing,
                    onUpdateProperty = propertyViewModel::updateEditableProperty,
                    onUpdateTenant = propertyViewModel::updateEditableTenant,
                    onAddTenant = propertyViewModel::addEditableTenant,
                    onToggleTenantDeletion = { tenantId ->
                        if (tenantsMarkedForDeletion.contains(tenantId)) {
                            tenantsMarkedForDeletion.remove(tenantId)
                        } else {
                            tenantsMarkedForDeletion.add(tenantId)
                        }
                    },
                    tenantsMarkedForDeletion = tenantsMarkedForDeletion
                )
            }
            if (isEditing) {
                FloatingActionButton(
                    onClick = {
                        val finalList = editableTenants.filter { !tenantsMarkedForDeletion.contains(it.id) }
                        propertyViewModel.syncAll(
                            propertyId = propertyId,
                            newProperty = editableProperty,
                            newTenantList = finalList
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
    propertyViewModel: PropertyViewModel,
    tenantList: List<Tenant>,
    isEditing: Boolean,
    onUpdateProperty: (Property) -> Unit,
    onUpdateTenant: (Int, Tenant) -> Unit,
    onAddTenant: () -> Pair<Int, Tenant>,
    onToggleTenantDeletion: (Long) -> Unit,
    tenantsMarkedForDeletion: List<Long>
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
                    isEditing = isEditing,
                    propertyViewModel = propertyViewModel

                )
                Spacer(modifier = Modifier.width(16.dp))
                PropertyPicture(modifier = Modifier.weight(0.6f))
            }
        }
        EditGeolocation(property, onUpdateProperty, isEditing)

        PropertyAccessInstructions(property, onUpdateProperty, isEditing)
        PropertyTenantsList(
            tenantList,
            isEditing,
            onUpdateTenant,
            onAddTenant,
            onToggleTenantDeletion,
            tenantsMarkedForDeletion
        )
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
    propertyViewModel: PropertyViewModel,
    modifier: Modifier = Modifier,
    isEditing: Boolean
) {
    val context = LocalContext.current
    Column(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            PropertyPostcode(property, onUpdateProperty, isEditing)
        }
        DirectionsButton(property, context, propertyViewModel, isEditing)
    }
}

@Composable
fun DirectionsButton(
    property: Property,
    context: Context,
    propertyViewModel: PropertyViewModel,
    isEditing: Boolean
) {
    if (!isEditing) {
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (property.longitude != null && property.latitude != null) {
                    openMaps(context, property.latitude.toString(), property.longitude.toString())
                } else {
                    propertyViewModel.switchShowNoMapAlert()
                }
            },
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

fun openMaps(context: Context, lat: String, lon: String) {
    val uri = Uri.parse("geo:$lat,$lon?q=$lat,$lon(Property)")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    intent.setPackage("com.google.android.apps.maps")
    context.startActivity(intent)
}

@Composable
fun NoMapDataAlert(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Location Unavailable") },
        text = {
            Text("Unable to show directions to property as the property does not have its geolocation data set.")
            Text("You can add geolocation data while editing.")
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        }
    )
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
fun PropertyPicture(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.property_picture_01),
            contentDescription = "Property picture",
            modifier = Modifier
                .fillMaxHeight()
                .clip(MaterialTheme.shapes.medium)
        )
    }
}

@Composable
fun EditGeolocation(
    property: Property,
    onUpdateProperty: (Property) -> Unit,
    isEditing: Boolean
) {
    if (isEditing) {
        var latText by remember { mutableStateOf(property.latitude?.toString() ?: "") }
        var lonText by remember { mutableStateOf(property.longitude?.toString() ?: "") }

        Card {
            Column(Modifier.padding(16.dp).fillMaxWidth()) {
                TextInput(
                    label = "Property Latitude",
                    text = latText,
                    onChange = {
                        latText = it
                        val value = it.toDoubleOrNull()
                        if (value != null) {
                            onUpdateProperty(property.copy(latitude = value))
                        }
                    }
                )
                TextInput(
                    label = "Property Longitude",
                    text = lonText,
                    onChange = {
                        lonText = it
                        val value = it.toDoubleOrNull()
                        if (value != null) {
                            onUpdateProperty(property.copy(longitude = value))
                        }
                    }
                )
            }
        }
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun PropertyTenantsList(
    tenants: List<Tenant>,
    isEditing: Boolean,
    onUpdateTenant: (Int, Tenant) -> Unit,
    onAddTenant: () -> Pair<Int, Tenant>,
    onToggleTenantDeletion: (Long) -> Unit,
    tenantsMarkedForDeletion: List<Long>,
    maxItemsCount: Int = 3
) {
    if (tenants.isEmpty() && !isEditing) return

    var tenantToEditInSheet by remember { mutableStateOf<Pair<Int, Tenant>?>(null) }

    if (tenantToEditInSheet != null) {
        val (index, tenant) = tenantToEditInSheet!!

        // set up a 'focus requester' so that when we add a new tenant
        // we can make the name field automatically highlighted
        val nameFocusRequester = remember { FocusRequester() }
        val keyboardController = LocalSoftwareKeyboardController.current

        LaunchedEffect(tenantToEditInSheet) {
            nameFocusRequester.requestFocus()
            keyboardController?.show()
        }

        ModalBottomSheet(onDismissRequest = { tenantToEditInSheet = null }) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .navigationBarsPadding()
            ) {
                Title("Edit Tenant Details")
                Spacer(modifier = Modifier.height(16.dp))
                TextInput(
                    modifier = Modifier.fillMaxWidth().focusRequester(nameFocusRequester),
                    label = "Name",
                    text = tenant.name,
                    onChange = {
                        val updatedTenant = tenant.copy(name = it)
                        onUpdateTenant(index, updatedTenant)
                        tenantToEditInSheet = index to updatedTenant
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextInput(
                    modifier = Modifier.fillMaxWidth(),
                    label = "Email",
                    text = tenant.email ?: "",
                    onChange = {
                        val updatedTenant = tenant.copy(email = it.ifBlank { null })
                        onUpdateTenant(index, updatedTenant)
                        tenantToEditInSheet = index to updatedTenant
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextInput(
                    modifier = Modifier.fillMaxWidth(),
                    label = "Phone Number",
                    text = tenant.phoneNumber ?: "",
                    onChange = {
                        val updatedTenant = tenant.copy(phoneNumber = it.ifBlank { null })
                        onUpdateTenant(index, updatedTenant)
                        tenantToEditInSheet = index to updatedTenant
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { tenantToEditInSheet = null },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Done")
                }
            }
        }
    }

    Card {
        Column(Modifier.padding(16.dp).fillMaxWidth()) {
            Title("Tenants")
            tenants.forEachIndexed { index, tenant ->
                val isMarkedForDeletion = tenantsMarkedForDeletion.contains(tenant.id)

                if (isEditing) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = (tenant.name.ifBlank { "New Tenant" }),
                            style = MaterialTheme.typography.bodyLarge,
                            textDecoration = if (isMarkedForDeletion) TextDecoration.LineThrough else null,
                            color = if (isMarkedForDeletion) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 16.dp)
                        )
                        IconButton(
                            onClick = { tenantToEditInSheet = index to tenant },
                            enabled = !isMarkedForDeletion
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit Tenant Details"
                            )
                        }
                        IconButton(onClick = { onToggleTenantDeletion(tenant.id) }) {
                            Icon(
                                imageVector = if (isMarkedForDeletion) Icons.AutoMirrored.Filled.Undo else Icons.Default.Clear,
                                contentDescription = if (isMarkedForDeletion) "Restore Tenant" else "Remove Tenant"
                            )
                        }
                    }
                } else {
                    if (!isMarkedForDeletion) {
                        Text(tenant.name)
                    }
                }
            }
            if (isEditing && tenants.size < maxItemsCount) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    val new = onAddTenant()
                    tenantToEditInSheet = new
                }) {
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
