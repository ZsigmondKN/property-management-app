package com.example.team07application.properties.property

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.team07application.R
import com.example.team07application.relational.property.PropertyWithTenantsUtilityBillsAndSuppliers
import com.example.team07application.LocalNavigator
import com.example.team07application.properties.data.Property
import com.example.team07application.tenant.data.Tenant

@Composable
fun PropertyScreen(
    propertyWithTenantsUtilityBillsAndSuppliers: PropertyWithTenantsUtilityBillsAndSuppliers,
    propertyId: Long,
    propertyViewModel: PropertyViewModel,
    modifier: Modifier = Modifier,
) {
    val navigator = LocalNavigator.current
    var showEditDialog by remember { mutableStateOf(false) }

    LaunchedEffect(propertyId) {
        propertyViewModel.loadPropertyDetails(propertyId)
    }

    // Register top button when this composable composes, and clear on dispose
    DisposableEffect(Unit) {
        navigator.updateTopButton(
            topButtonIcon = { Icon(Icons.Filled.Edit, contentDescription = "Edit") },
            topButtonAction = { showEditDialog = true }
        )
        onDispose {
            navigator.clearTopButton()
        }
    }

    // Compose AlertDialog for edit action
    if (showEditDialog) {
        val accessInstructions = remember {
            mutableStateListOf<String>().apply {
                propertyViewModel.propertyDetails?.property?.accessInstructions?.let { value -> if (value.isNotBlank()) add(value) }
            }
        }
        val tenantList = remember {
            mutableStateListOf(*(propertyViewModel.propertyDetails?.tenants?.map { it } ?.toTypedArray() ?: emptyArray()))
        }
        val updatedAccessInstructions = remember { mutableStateListOf<String>() }
        val updatedTenants = remember { mutableStateListOf<Tenant>() }


        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Property") },
            text = {
                Column {
                    Text(text = "Edit Property Access Instructions", textDecoration = TextDecoration.Underline)
                    EditProperty(
                        itemType = "Access Instructions",
                        originalList = accessInstructions as SnapshotStateList<Any>,
                        onItemsChanged = { newList ->
                            updatedAccessInstructions.clear()
                            updatedAccessInstructions.addAll(newList.filterIsInstance<String>())
                        },
                        itemAddButton = "Add Access Instructions",
                        maxItemsCount = 1
                    )

                    Text(text = "Edit Tenants:", textDecoration = TextDecoration.Underline)
                    EditProperty(
                        itemType = "Tenant",
                        originalList = tenantList as SnapshotStateList<Any>,
                        onItemsChanged = { newList ->
                            updatedTenants.clear()
                            updatedTenants.addAll(newList.filterIsInstance<Tenant>())
                        },
                        itemAddButton = "Add Tenant"
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showEditDialog = false
                        propertyViewModel.syncAccessInstructions(propertyId, updatedAccessInstructions.firstOrNull() ?: "")
                        propertyViewModel.syncTenantList(propertyId,updatedTenants) }
                ) {
                    Text("Save")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background)
    ) {
        val uiProperty = propertyViewModel.propertyDetails
            ?: propertyWithTenantsUtilityBillsAndSuppliers // use this until loaded

        PropertyDetails(uiProperty)
    }
}

@Composable
fun PropertyDetails(
    propertyWithTenantsUtilityBillsAndSuppliers: PropertyWithTenantsUtilityBillsAndSuppliers
) {
    Column(
        modifier = Modifier
            .padding(20.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .height(160.dp)
        ) {
            PropertyAddress(
                propertyWithTenantsUtilityBillsAndSuppliers = propertyWithTenantsUtilityBillsAndSuppliers,
                modifier = Modifier.weight(0.4f),
            )
            PropertyPicture(modifier = Modifier.weight(0.6f))
        }
        Spacer(modifier = Modifier.height(20.dp))

        PropertyAccessInstructions(propertyWithTenantsUtilityBillsAndSuppliers)
        PropertyTenantsList(propertyWithTenantsUtilityBillsAndSuppliers)
    }
}

@Composable
fun PropertyAddress(
    propertyWithTenantsUtilityBillsAndSuppliers: PropertyWithTenantsUtilityBillsAndSuppliers,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxHeight(),
    ) {
        Text(propertyWithTenantsUtilityBillsAndSuppliers.property.postcode, fontSize = 22.sp, color = MaterialTheme.colorScheme.onBackground)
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
        modifier = modifier
            .fillMaxSize()
    )
}

@Composable
fun PropertyAccessInstructions(propertyWithTenantsUtilityBillsAndSuppliers: PropertyWithTenantsUtilityBillsAndSuppliers) {
    val accessInstructions = propertyWithTenantsUtilityBillsAndSuppliers.property.accessInstructions
    if (!accessInstructions.isNullOrBlank()) {
        // TODO: Make this optional
        Text(text = "Property Access Instructions", textDecoration = TextDecoration.Underline)
        Text(accessInstructions)
    }
}

@Composable
fun PropertyTenantsList(propertyWithTenantsUtilityBillsAndSuppliers: PropertyWithTenantsUtilityBillsAndSuppliers) {
    val tenants = propertyWithTenantsUtilityBillsAndSuppliers.tenants.joinToString("\n") { it.name }
    if (tenants.isNotBlank()) {
        Text(text = "Tenants:", textDecoration = TextDecoration.Underline)
        Text(tenants)
    }
}

@Composable
fun TextInput(modifier: Modifier, label: String, text: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = text,
        onValueChange = { onChange(it) },
        label = { Text(label) },
        modifier = modifier
    )
}

@Composable
fun EditProperty(
    itemType: String,
    originalList: SnapshotStateList<Any>,
    onItemsChanged: (SnapshotStateList<Any>) -> Unit,
    itemAddButton: String,
    maxItemsCount: Int = 10
) {
    val editableList = remember { originalList.map { it }.toMutableStateList() }
    LaunchedEffect(editableList.toList()) {
        onItemsChanged(editableList)
    }
    editableList.forEachIndexed { index, item ->
        val label = if (editableList.size > 1) "$itemType ${index + 1}" else itemType
        Card {
            Row {
                if (item is Tenant) {
                    TextInput(
                        label = label,
                        text = item.name,
                        onChange = { newValue ->
                            editableList[index] = item.copy(name = newValue)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (item is String) {
                    TextInput(
                        label = label,
                        text = item,
                        onChange = { newValue ->
                            editableList[index] = newValue
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                IconButton(onClick = { editableList.removeAt(index) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete $label")
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
    if (editableList.size < maxItemsCount) {
        Button(onClick = {
            editableList.add(
                if (itemType == "Tenant") {
                    Tenant(name = "", email = "", phoneNumber = "")
                }
                else
                    ""
            )
        }) {
            Text(itemAddButton)
        }
    }
}