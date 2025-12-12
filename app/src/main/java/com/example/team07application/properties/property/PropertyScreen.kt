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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Surface
import com.example.team07application.relational.bill.UtilityBillWithTenantsBills
import com.example.team07application.utilitybills.utilitybill.IndividualUtilityBillScreen
import com.example.team07application.utilitysuppliers.data.UtilitySupplier
import java.time.ZoneId
import java.time.format.DateTimeFormatter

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
    val editableSupplier = propertyViewModel.editableSuppliers
    val tenantsMarkedForDeletion = remember { mutableStateListOf<Long>() }
    val suppliersMarkedForDeletion = remember { mutableStateListOf<Long>() }

    // Snapshot copies of original values when entering edit mode
    val originalPropertySnapshot = remember { mutableStateOf<Property?>(null) }
    val originalTenantsSnapshot = remember { mutableStateListOf<Tenant>() }
    val originalSupplierSnapshot = remember { mutableStateListOf<UtilitySupplier>()}

    // Controls whether we should show the confirm-changes dialog
    val showConfirmEditsDialog = remember { mutableStateOf(false) }

    // Snapshot of computed diffs to show in the confirmation dialog (avoid recomputing twice)
    val confirmPropertyChanges = remember { mutableStateOf<List<String>>(emptyList()) }
    val confirmTenantsAdded = remember { mutableStateOf<List<Tenant>>(emptyList()) }
    val confirmTenantsDeleted = remember { mutableStateOf<List<Tenant>>(emptyList()) }
    val confirmFinalTenantList = remember { mutableStateOf<List<Tenant>>(emptyList()) }
    val confirmSuppliersAdded = remember { mutableStateOf<List<UtilitySupplier>>(emptyList())}
    val confirmSuppliersDeleted = remember { mutableStateOf<List<UtilitySupplier>>(emptyList())}
    val confirmFinalSupplierList = remember { mutableStateOf<List<UtilitySupplier>>(emptyList())}

    LaunchedEffect(propertyId) {
        propertyViewModel.loadPropertyDetails(propertyId)
    }

    // Register top button when this composable composes, and clear on dispose
    LaunchedEffect(isEditing) {
        if (!isEditing) {
            tenantsMarkedForDeletion.clear()
            suppliersMarkedForDeletion.clear()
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
            originalSupplierSnapshot.clear()
            originalSupplierSnapshot.addAll(editableSupplier)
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
                    billList = propertyViewModel.propertyBills,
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
                    onToggleSupplierDeletion = { supplierId ->
                        if (suppliersMarkedForDeletion.contains(supplierId)) {
                            suppliersMarkedForDeletion.remove(supplierId)
                        } else {
                            suppliersMarkedForDeletion.add(supplierId)
                        }
                    },

                    tenantsMarkedForDeletion = tenantsMarkedForDeletion,
                    suppliersMarkedForDeletion = suppliersMarkedForDeletion,
                    onUtilityBillClick = { billWithTenants ->
                        navigator.to(
                            title = billWithTenants.utilitySupplier.name + " Bill",
                            content = { innerPadding ->
                                IndividualUtilityBillScreen(
                                    innerPadding = innerPadding,
                                    billWithTenants = billWithTenants
                                )
                            }
                        )
                    }
                )

                Spacer(modifier = Modifier.height(96.dp))
            }

            if (isEditing) {
                FloatingActionButton(
                    onClick = {
                        // Compute final tenant list after removals
                        val finalList = editableTenants.filter { !tenantsMarkedForDeletion.contains(it.id) }

                        val finalSupplierList = editableSupplier.filter { !suppliersMarkedForDeletion.contains(it.id) }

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

                        // utility suppliers to be added or deleted
                        val origSupplierIds = originalSupplierSnapshot.map {it.id}.toSet()
                        val finalSupplierIds = finalSupplierList.map { it.id }.toSet()

                        val suppliersAdded = finalSupplierList.filter { it.id !in origSupplierIds }
                        val suppliersDeleted = originalSupplierSnapshot.filter { it.id !in finalSupplierIds }

                        val hasAnyChanges = propertyChanges.isNotEmpty() || tenantsAdded.isNotEmpty() || tenantsDeleted.isNotEmpty() || suppliersAdded.isNotEmpty() || suppliersDeleted.isNotEmpty()

                        if (hasAnyChanges) {
                            confirmPropertyChanges.value = propertyChanges.toList()
                            confirmTenantsAdded.value = tenantsAdded.toList()
                            confirmTenantsDeleted.value = tenantsDeleted.toList()
                            confirmFinalTenantList.value = finalList.toList()
                            confirmSuppliersAdded.value = suppliersAdded.toList()
                            confirmSuppliersDeleted.value = suppliersDeleted.toList()
                            confirmFinalSupplierList.value = finalSupplierList.toList()
                            showConfirmEditsDialog.value = true
                        } else {
                            propertyViewModel.syncAll(
                                propertyId = propertyId,
                                newProperty = editableProperty,
                                newTenantList = finalList,
                                newSupplierList = finalSupplierList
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
                    suppliersAdded = confirmSuppliersAdded.value,
                    suppliersDeleted = confirmSuppliersDeleted.value,
                    onDismiss = {
                        showConfirmEditsDialog.value = false
                        confirmPropertyChanges.value = emptyList()
                        confirmTenantsAdded.value = emptyList()
                        confirmTenantsDeleted.value = emptyList()
                        confirmFinalTenantList.value = emptyList()
                        confirmSuppliersAdded.value = emptyList()
                        confirmSuppliersDeleted.value = emptyList()
                        confirmFinalSupplierList.value = emptyList()
                    },
                    onConfirm = {
                        showConfirmEditsDialog.value = false
                        propertyViewModel.syncAll(
                            propertyId = propertyId,
                            newProperty = editableProperty,
                            newTenantList = confirmFinalTenantList.value,
                            newSupplierList = confirmFinalSupplierList.value
                        )

                        // Reset everything
                        tenantsMarkedForDeletion.clear()
                        confirmPropertyChanges.value = emptyList()
                        confirmTenantsAdded.value = emptyList()
                        confirmTenantsDeleted.value = emptyList()
                        confirmFinalTenantList.value = emptyList()
                        confirmFinalSupplierList.value = emptyList()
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
    billList: List<UtilityBillWithTenantsBills>,
    isEditing: Boolean,
    onUpdateProperty: (Property) -> Unit,
    onUpdateTenant: (Int, Tenant) -> Unit,
    onAddTenant: () -> Pair<Int, Tenant>,
    onToggleTenantDeletion: (Long) -> Unit,
    onToggleSupplierDeletion: (Long) -> Unit,
    tenantsMarkedForDeletion: List<Long>,
    suppliersMarkedForDeletion: List<Long>,
    onUtilityBillClick: (UtilityBillWithTenantsBills) -> Unit
) {
    Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Card {
            Column(Modifier.padding(16.dp).fillMaxWidth()) {
                if (isEditing) Title("Property Details")
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .height(180.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.weight(0.4f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isEditing) {
                            PropertyAddress(property, onUpdateProperty)
                            PropertyPostcode(property, onUpdateProperty, true, showTitle = false)
                        } else {
                            PropertyPostcode(property, onUpdateProperty, false, showTitle = true)
                            DirectionsButton(property, LocalContext.current, propertyViewModel,false)
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    PropertyPicture(
                        property = property,
                        modifier = Modifier.weight(0.6f),
                        onUpdateProperty = onUpdateProperty,
                        isEditing = isEditing
                    )
                }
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
        PropertySuppliersList(
            suppliers = propertyViewModel.editableSuppliers,
            isEditing = isEditing,
            onUpdateSupplier = propertyViewModel::updateEditableSuppliers,
            onAddSupplier = propertyViewModel::addEditableSupplier,
            onToggleSupplierDeletion,
            onRemoveUnsavedSupplier = { index ->
                propertyViewModel.removeEditableSuppliers(index)
            },
            suppliersMarkedForDeletion = suppliersMarkedForDeletion
            )
        if (billList.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Title("Utility Bills")
                billList.forEach { bill ->
                    PropertyUtilityBill(
                        bill,
                        onUtilityBillClick = onUtilityBillClick
                    )
                }
            }
        }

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
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.property_picture_placeholder),
                    contentDescription = "Property picture",
                    modifier = Modifier.fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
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
    isEditing: Boolean,
    showTitle: Boolean = true
) {
    if (showTitle) Title("Postcode")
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
            if (isEditing) {
                TextInput(
                    label = "Access Instructions",
                    text = accessInstructions ?: "",
                    onChange = { onUpdateProperty(property.copy(accessInstructions = it.ifBlank { null })) }
                )
            } else {
                Text(accessInstructions!!)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertySuppliersList(
    suppliers: List<UtilitySupplier>,
    isEditing: Boolean,
    onUpdateSupplier: (Int, UtilitySupplier) -> Unit,
    onAddSupplier: () -> Pair<Int, UtilitySupplier>,
    onToggleSupplierDeletion: (Long) -> Unit,
    onRemoveUnsavedSupplier: (Int) -> Unit,
    suppliersMarkedForDeletion: List<Long>,
    maxItemsCount: Int = 6
) {
    if (suppliers.isEmpty() && !isEditing) return

    val supplierToEditInSheet = remember { mutableStateOf<Pair<Int, UtilitySupplier>?>(null) }

    if (supplierToEditInSheet.value != null) {
        val (index, supplier) = supplierToEditInSheet.value!!

        val nameFocusRequester = remember { FocusRequester() }
        val keyboardController = LocalSoftwareKeyboardController.current

        LaunchedEffect(supplierToEditInSheet.value) {
            nameFocusRequester.requestFocus()
            keyboardController?.show()
        }

        ModalBottomSheet(onDismissRequest = { supplierToEditInSheet.value = null }) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .navigationBarsPadding()
            ) {
                Title("Edit Utility Supplier")
                Spacer(modifier = Modifier.height(16.dp))

                //Supplier name
                TextInput(
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(nameFocusRequester),
                    label = "Supplier Name",
                    text = supplier.name,
                    onChange = {
                        val updated = supplier.copy(name = it)
                        onUpdateSupplier(index, updated)
                        supplierToEditInSheet.value = index to updated
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextInput(
                    modifier = Modifier.fillMaxWidth(),
                    label = "Utility Type",
                    text = supplier.utilityType,
                    onChange = {
                        val updated = supplier.copy(utilityType = it)
                        onUpdateSupplier(index, updated)
                        supplierToEditInSheet.value = index to updated
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { supplierToEditInSheet.value = null },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Done")
                }
            }
        }
    }

    Card {
        Column(
            Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Title("Utility Suppliers")

            suppliers.forEachIndexed { index, supplier ->
                val isMarkedForDeletion = suppliersMarkedForDeletion.contains(supplier.id)

                if (isEditing) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = supplier.name.ifBlank { "New Supplier" },
                            style = MaterialTheme.typography.bodyLarge,
                            textDecoration = if (isMarkedForDeletion) TextDecoration.LineThrough else null,
                            color = if (isMarkedForDeletion)
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            else
                                MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 16.dp)
                        )

                        IconButton(
                            onClick = { supplierToEditInSheet.value = index to supplier },
                            enabled = !isMarkedForDeletion
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit Supplier"
                            )
                        }

                        IconButton(onClick = {
                            if (supplier.id == 0L && supplier.name.isBlank() && supplier.utilityType.isBlank()) {
                                onRemoveUnsavedSupplier(index)
                            } else {
                                onToggleSupplierDeletion(supplier.id)
                            }
                        }) {
                            Icon(
                                imageVector = if (isMarkedForDeletion)
                                    Icons.AutoMirrored.Filled.Undo
                                else
                                    Icons.Default.Clear,
                                contentDescription = if (isMarkedForDeletion) "Restore Supplier" else "Remove Supplier"
                            )
                        }
                    }
                } else {
                    if (!isMarkedForDeletion) {
                        Text(
                            text = "${supplier.name} (${supplier.utilityType})",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            if (isEditing && suppliers.size < maxItemsCount) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    val new = onAddSupplier()
                    supplierToEditInSheet.value = new
                }) {
                    Text("Add Supplier")
                }
            }
        }
    }
}

@Composable
fun PropertyUtilityBill(
    bills: UtilityBillWithTenantsBills,
    onUtilityBillClick: (UtilityBillWithTenantsBills) -> Unit
){
    val bill = bills.bill
    val supplier = bills.utilitySupplier
    val icon = when {
        supplier.utilityType.contains("Electric", true) -> Icons.Default.WbSunny
        supplier.utilityType.contains("Gas", true) -> Icons.Default.LocalFireDepartment
        supplier.utilityType.contains("Water", true) -> Icons.Default.WaterDrop
        supplier.utilityType.contains("Internet", true) -> Icons.Default.Wifi
        else -> Icons.Default.Receipt
    }

    val formatter = remember {
        DateTimeFormatter.ofPattern("dd MMMM yyyy").withZone(ZoneId.systemDefault())
    }

    val calculations = remember(bills) {
        val today = java.time.LocalDate.now()
        val zoneId = ZoneId.systemDefault()
        val isLateCalc = !bills.isPaid && bills.tenantBills.any {
            !it.isPaid && it.dueDate != null && it.dueDate.atZone(zoneId).toLocalDate().isBefore(today)
        }

        val dateCalc = bills.tenantBills.mapNotNull { it.dueDate }.minOrNull() ?: bill.issueDate

        Pair(isLateCalc, dateCalc)
    }

    val displayDate = calculations.second

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        onClick = {onUtilityBillClick(bills)},
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ){
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()){
                    Icon(
                        imageVector = icon,
                        tint = MaterialTheme.colorScheme.onSurface,
                        contentDescription = "Bill type icon",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column (modifier = Modifier.weight(1f)) {
                Text(
                    text = supplier.name,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "Issued: ${formatter.format(bill.issueDate)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Text(
                    text = "Due: ${formatter.format(displayDate)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "£${"%,.2f".format(bill.amount)}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "Next",
                )
            }
        }
    }
}

@Composable
fun ConfirmEditsDialog(
    propertyChanges: List<String>,
    tenantsAdded: List<Tenant>,
    tenantsDeleted: List<Tenant>,
    suppliersAdded: List<UtilitySupplier>,
    suppliersDeleted: List<UtilitySupplier>,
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

                // Suppliers added
                if (suppliersAdded.isNotEmpty()) {
                    Text(
                        text = "Utility suppliers to add (${suppliersAdded.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        suppliersAdded.forEach { s ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ){
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column{
                                    Text(
                                        s.name.ifBlank { "New Supplier" },
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        s.utilityType,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Suppliers deleted
                if (suppliersDeleted.isNotEmpty()) {
                    Text(
                        text = "Utility suppliers to delete (${suppliersDeleted.size}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        suppliersDeleted.forEach { s ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        s.name.ifBlank { "Unnamed Supplier" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        s.utilityType,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (propertyChanges.isEmpty() && tenantsAdded.isEmpty() && tenantsDeleted.isEmpty() && suppliersAdded.isEmpty() && suppliersDeleted.isEmpty()) {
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
