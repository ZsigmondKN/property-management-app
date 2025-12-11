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
import androidx.compose.material3.HorizontalDivider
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

import com.example.team07application.properties.components.SelectImage
import com.example.team07application.properties.components.UriImage
import com.example.team07application.map.MapPinPicker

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

    // Snapshot copies of original values when entering edit mode
    val originalPropertySnapshot = remember { mutableStateOf<Property?>(null) }
    val originalTenantsSnapshot = remember { mutableStateListOf<Tenant>() }

    // Controls whether we should show the confirm-changes dialog
    val showConfirmEditsDialog = remember { mutableStateOf(false) }

    // Snapshot of computed diffs to show in the confirmation dialog (avoid recomputing twice)
    val confirmPropertyChanges = remember { mutableStateOf<List<String>>(emptyList()) }
    val confirmTenantsAdded = remember { mutableStateOf<List<Tenant>>(emptyList()) }
    val confirmTenantsDeleted = remember { mutableStateOf<List<Tenant>>(emptyList()) }
    val confirmFinalTenantList = remember { mutableStateOf<List<Tenant>>(emptyList()) }

    LaunchedEffect(propertyId) {
        propertyViewModel.loadPropertyDetails(propertyId)
    }

    // Register top button when this composable composes, and clear on dispose
    LaunchedEffect(isEditing) {
        if (!isEditing) {
            tenantsMarkedForDeletion.clear()
            // clear snapshots when leaving edit mode
            originalPropertySnapshot.value = null
            originalTenantsSnapshot.clear()
            // clear any pending confirm dialog state
            confirmPropertyChanges.value = emptyList()
            confirmTenantsAdded.value = emptyList()
            confirmTenantsDeleted.value = emptyList()
            confirmFinalTenantList.value = emptyList()
        } else {
            // entering edit mode: capture a snapshot of the current editable values
            originalPropertySnapshot.value = editableProperty
            originalTenantsSnapshot.clear()
            originalTenantsSnapshot.addAll(editableTenants)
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

                Spacer(modifier = Modifier.height(96.dp))
            }

            if (isEditing) {
                FloatingActionButton(
                    onClick = {
                        // Compute final tenant list after removals
                        val finalList = editableTenants.filter { !tenantsMarkedForDeletion.contains(it.id) }

                        // Compute changes between original and edited values
                        val origProp = originalPropertySnapshot.value
                        val propertyChanges = mutableListOf<String>()
                        if (origProp != null) {
                            if (origProp.address != editableProperty.address) propertyChanges.add("Address: '${origProp.address}' -> '${editableProperty.address}'")
                            if (origProp.postcode != editableProperty.postcode) propertyChanges.add("Postcode: '${origProp.postcode}' -> '${editableProperty.postcode}'")
                            if (origProp.latitude != editableProperty.latitude) propertyChanges.add("Latitude: '${origProp.latitude}' -> '${editableProperty.latitude}'")
                            if (origProp.longitude != editableProperty.longitude) propertyChanges.add("Longitude: '${origProp.longitude}' -> '${editableProperty.longitude}'")
                            if (origProp.accessInstructions != editableProperty.accessInstructions) propertyChanges.add("Access Instructions: '${origProp.accessInstructions}' -> '${editableProperty.accessInstructions}'")
                        } else {
                            // If the originals are null we assume all new fields
                            propertyChanges.add("(All property fields may have changed)")
                        }

                        // Determine which tenants will be added and which tenants will be deleted
                        val origTenantIds = originalTenantsSnapshot.map { it.id }.toSet()
                        val finalTenantIds = finalList.map { it.id }.toSet()

                        val tenantsAdded = finalList.filter { it.id !in origTenantIds }
                        val tenantsDeleted = originalTenantsSnapshot.filter { it.id !in finalTenantIds }

                        val hasAnyChanges = propertyChanges.isNotEmpty() || tenantsAdded.isNotEmpty() || tenantsDeleted.isNotEmpty()

                        if (hasAnyChanges) {
                            confirmPropertyChanges.value = propertyChanges.toList()
                            confirmTenantsAdded.value = tenantsAdded.toList()
                            confirmTenantsDeleted.value = tenantsDeleted.toList()
                            confirmFinalTenantList.value = finalList.toList()
                            showConfirmEditsDialog.value = true
                        } else {
                            propertyViewModel.syncAll(
                                propertyId = propertyId,
                                newProperty = editableProperty,
                                newTenantList = finalList
                            )
                        }
                    },
                    modifier = Modifier
                        .padding(24.dp)
                        .align(Alignment.BottomEnd),
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Save")
                }
            }

            if (showConfirmEditsDialog.value) {
                ConfirmEditsDialog(
                    propertyChanges = confirmPropertyChanges.value,
                    tenantsAdded = confirmTenantsAdded.value,
                    tenantsDeleted = confirmTenantsDeleted.value,
                    onDismiss = {
                        showConfirmEditsDialog.value = false
                        confirmPropertyChanges.value = emptyList()
                        confirmTenantsAdded.value = emptyList()
                        confirmTenantsDeleted.value = emptyList()
                        confirmFinalTenantList.value = emptyList()
                    },
                    onConfirm = {
                        showConfirmEditsDialog.value = false
                        propertyViewModel.syncAll(
                            propertyId = propertyId,
                            newProperty = editableProperty,
                            newTenantList = confirmFinalTenantList.value
                        )

                        // Reset everything
                        tenantsMarkedForDeletion.clear()
                        confirmPropertyChanges.value = emptyList()
                        confirmTenantsAdded.value = emptyList()
                        confirmTenantsDeleted.value = emptyList()
                        confirmFinalTenantList.value = emptyList()
                    }
                )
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
                PropertyPicture(
                    property = property,
                    modifier = Modifier.weight(0.6f),
                    onUpdateProperty = onUpdateProperty,
                    isEditing = isEditing
                )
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
fun EditGeolocation(
    property: Property,
    onUpdateProperty: (Property) -> Unit,
    isEditing: Boolean
) {
    if (!isEditing) return

    var latText by remember { mutableStateOf(property.latitude?.toString() ?: "") }
    var lonText by remember { mutableStateOf(property.longitude?.toString() ?: "") }
    var showMapPicker by remember { mutableStateOf(false) }

    LaunchedEffect(property.latitude, property.longitude) {
        latText = property.latitude?.toString() ?: ""
        lonText = property.longitude?.toString() ?: ""
    }

    Card {
        Column(Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Title("Property Geolocation")

            // Manual entry
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = latText,
                    onValueChange = { v ->
                        latText = v
                        val parsed = v.toDoubleOrNull()
                        if (parsed != null) {
                            onUpdateProperty(property.copy(latitude = parsed))
                        } else if (v.isBlank()) {
                            onUpdateProperty(property.copy(latitude = null))
                        }
                    },
                    label = { Text("Latitude") },
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = lonText,
                    onValueChange = { v ->
                        lonText = v
                        val parsed = v.toDoubleOrNull()
                        if (parsed != null) {
                            onUpdateProperty(property.copy(longitude = parsed))
                        } else if (v.isBlank()) {
                            onUpdateProperty(property.copy(longitude = null))
                        }
                    },
                    label = { Text("Longitude") },
                    modifier = Modifier.weight(1f)
                )
            }

            // Map picker entry
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { showMapPicker = true }) {
                    Icon(imageVector = Icons.Filled.LocationOn, contentDescription = "Pick on map")
                    Spacer(Modifier.width(8.dp))
                    Text("Pick on map")
                }

                TextButton(onClick = {
                    latText = ""
                    lonText = ""
                    onUpdateProperty(property.copy(latitude = null, longitude = null))
                }) {
                    Text("Clear")
                }

                Spacer(modifier = Modifier.weight(1f))

                val latValid = latText.isBlank() || latText.toDoubleOrNull() != null
                val lonValid = lonText.isBlank() || lonText.toDoubleOrNull() != null
                if (!latValid || !lonValid) {
                    Text("Invalid coordinates", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showMapPicker) {
        // initialise at existing coordinates or fallback to city centre coordinates
        val initialLat = property.latitude ?: 53.38049489879234
        val initialLon = property.longitude ?: -1.4722631736198848

        MapPinPicker(
            initialLatitude = initialLat,
            initialLongitude = initialLon,
            onLocationSelected = { latitude, longitude ->
                latText = latitude.toString()
                lonText = longitude.toString()
                onUpdateProperty(property.copy(latitude = latitude, longitude = longitude))
                showMapPicker = false
            },
            onDismiss = { showMapPicker = false }
        )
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
    maxItemsCount: Int = 6
) {
    if (tenants.isEmpty() && !isEditing) return

    val tenantToEditInSheet = remember { mutableStateOf<Pair<Int, Tenant>?>(null) }

    if (tenantToEditInSheet.value != null) {
        val (index, tenant) = tenantToEditInSheet.value!!

        // set up a 'focus requester' so that when we add a new tenant
        // we can make the name field automatically highlighted
        val nameFocusRequester = remember { FocusRequester() }
        val keyboardController = LocalSoftwareKeyboardController.current

        LaunchedEffect(tenantToEditInSheet.value) {
            nameFocusRequester.requestFocus()
            keyboardController?.show()
        }

        ModalBottomSheet(onDismissRequest = { tenantToEditInSheet.value = null }) {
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
                        tenantToEditInSheet.value = index to updatedTenant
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
                        tenantToEditInSheet.value = index to updatedTenant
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
                        tenantToEditInSheet.value = index to updatedTenant
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { tenantToEditInSheet.value = null },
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
                            onClick = { tenantToEditInSheet.value = index to tenant },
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
                    tenantToEditInSheet.value = new
                }) {
                    Text("Add Tenant")
                }
            }
        }
    }
}

@Composable
fun ConfirmEditsDialog(
    propertyChanges: List<String>,
    tenantsAdded: List<Tenant>,
    tenantsDeleted: List<Tenant>,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        text = {
            Column(modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
            ) {
                Column {
                    Text(
                        text = "Review changes",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Are you sure you want to make the following changes?",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                // Property changes section
                if (propertyChanges.isNotEmpty()) {
                    Text(
                        text = "Property changes (${propertyChanges.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        propertyChanges.forEach { change ->
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(
                                    text = change,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Tenants added
                if (tenantsAdded.isNotEmpty()) {
                    Text(
                        text = "Tenants to add (${tenantsAdded.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        tenantsAdded.forEach { t ->
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(t.name.ifBlank { "New Tenant" }, style = MaterialTheme.typography.bodyMedium)
                                    if (!t.email.isNullOrBlank()) {
                                        Text(t.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Tenants deleted
                if (tenantsDeleted.isNotEmpty()) {
                    Text(
                        text = "Tenants to delete (${tenantsDeleted.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        tenantsDeleted.forEach { t ->
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(t.name.ifBlank { "Unnamed Tenant" }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                    if (!t.email.isNullOrBlank()) {
                                        Text(t.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (propertyChanges.isEmpty() && tenantsAdded.isEmpty() && tenantsDeleted.isEmpty()) {
                    Text(
                        text = "No changes detected.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    )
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
