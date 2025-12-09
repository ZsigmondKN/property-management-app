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
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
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
    var isEditing by remember { mutableStateOf(false) }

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
            topButtonAction = { isEditing = !isEditing }
        )
    }

    val originalProperty = remember(propertyViewModel.propertyDetails) {
        propertyViewModel.propertyDetails?.property ?: propertyWithTenantsUtilityBillsAndSuppliers.property
    }
    var editableProperty by remember(originalProperty) { mutableStateOf(originalProperty.copy()) }

    val originalTenants = remember(propertyViewModel.propertyDetails) {
        propertyViewModel.propertyDetails?.tenants
            ?: propertyWithTenantsUtilityBillsAndSuppliers.tenants
    }

    val editableTenants = remember(originalTenants) { originalTenants.toMutableStateList() }


    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(color = MaterialTheme.colorScheme.background)
        ) {
            PropertyDetails(
                property = editableProperty,
                onPropertyChange = { editableProperty = it },
                tenantList = editableTenants,
                isEditing = isEditing
            )
        }
        if (isEditing) {
            FloatingActionButton(
                onClick = {
                    isEditing = false
                    propertyViewModel.syncProperty(propertyId, editableProperty)
                    propertyViewModel.syncTenantList(propertyId, editableTenants.toList())
                },
                modifier = Modifier
                    .padding(24.dp)
                    .align(Alignment.BottomEnd),
            ) {
                Icon(Icons.Default.Check, contentDescription = "Save")
            }
        }
    }
    // Reset editable values on cancel
    LaunchedEffect(isEditing) {
        if (!isEditing) {
            editableProperty = originalProperty.copy()
            editableTenants.clear()
            editableTenants.addAll(originalTenants)
        }
    }
}

@Composable
fun PropertyDetails(
    property: Property,
    onPropertyChange: (Property) -> Unit,
    tenantList: SnapshotStateList<Tenant>,
    isEditing: Boolean
) {
    Column(
        modifier = Modifier.padding(20.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.height(160.dp)
        ) {
            PropertyAddress(
                property = property,
                onPropertyChange = onPropertyChange,
                modifier = Modifier.weight(0.4f),
                isEditing = isEditing
            )
            PropertyPicture(modifier = Modifier.weight(0.6f))
        }
        Spacer(modifier = Modifier.height(20.dp))

        PropertyAccessInstructions(
            property = property,
            onPropertyChange = onPropertyChange,
            isEditing = isEditing
        )
        PropertyTenantsList(tenants = tenantList, isEditing = isEditing)
    }
}

@Composable
fun PropertyAddress(
    property: Property,
    onPropertyChange: (Property) -> Unit,
    modifier: Modifier = Modifier,
    isEditing: Boolean
) {
    Column(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        PropertyPostcode(property, onPropertyChange, isEditing)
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
fun PropertyPostcode(
    property: Property,
    onPropertyChange: (Property) -> Unit,
    isEditing: Boolean
) {
    Text(text = "Postcode", textDecoration = TextDecoration.Underline)
    if (isEditing) {
        TextInput(
            label = "Postcode",
            text = property.postcode,
            onChange = { newValue ->
                onPropertyChange(property.copy(postcode = newValue))
            }
        )
    } else {
        Text(property.postcode, fontSize = 20.sp, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
fun PropertyAccessInstructions(
    property: Property,
    onPropertyChange: (Property) -> Unit,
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
                    onChange = { newValue ->
                        onPropertyChange(property.copy(accessInstructions = newValue))
                    }
                )
                IconButton(
                    onClick = { onPropertyChange(property.copy(accessInstructions = "")) }
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Tenant")
                }
            }
        } else {
            Text(property.accessInstructions)
        }
    } else if (isEditing) {
        Button(
            onClick = { onPropertyChange(property.copy(accessInstructions = "New instruction")) }
        ) {
            Text("Add Access Instruction")
        }
    }
}

@Composable
fun PropertyTenantsList(
    tenants: SnapshotStateList<Tenant>,
    isEditing: Boolean,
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
                        onChange = { newValue ->
                            tenants[index] = tenant.copy(name = newValue)
                        }
                    )
                    IconButton(
                        onClick = { tenants.removeAt(index) }
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Tenant")
                    }
                }
            } else {
                Text(tenant.name)
            }
        }
        if (isEditing && tenants.size < maxItemsCount) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = {
                tenants.add(Tenant(name = "", email = "", phoneNumber = ""))
            }) {
                Text("Add Tenant")
            }
        }
    }
}

@Composable
fun TextInput(modifier: Modifier = Modifier, label: String, text: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = text,
        onValueChange = { onChange(it) },
        label = { Text(label) },
        modifier = modifier
    )
}
//
//@Composable
//fun EditProperty(
//    itemType: String,
//    originalList: SnapshotStateList<Any>,
//    onItemsChanged: (SnapshotStateList<Any>) -> Unit,
//    itemAddButton: String,
//    maxItemsCount: Int = 10
//) {
//    val editableList = remember { originalList.map { it }.toMutableStateList() }
//    LaunchedEffect(editableList.toList()) {
//        onItemsChanged(editableList)
//    }
//    editableList.forEachIndexed { index, item ->
//        val label = if (editableList.size > 1) "$itemType ${index + 1}" else itemType
//        Card {
//            Row {
//                if (item is Tenant) {
//                    TextInput(
//                        label = label,
//                        text = item.name,
//                        onChange = { newValue ->
//                            editableList[index] = item.copy(name = newValue)
//                        },
//                        modifier = Modifier.weight(1f)
//                    )
//                }
//
//                if (item is String) {
//                    TextInput(
//                        label = label,
//                        text = item,
//                        onChange = { newValue ->
//                            editableList[index] = newValue
//                        },
//                        modifier = Modifier.weight(1f)
//                    )
//                }
//
//                IconButton(onClick = { editableList.removeAt(index) }) {
//                    Icon(Icons.Default.Delete, contentDescription = "Delete $label")
//                }
//            }
//        }
//        Spacer(modifier = Modifier.height(8.dp))
//    }
//    if (editableList.size < maxItemsCount) {
//        Button(onClick = {
//            editableList.add(
//                if (itemType == "Tenant") {
//                    Tenant(name = "", email = "", phoneNumber = "")
//                }
//                else
//                    ""
//            )
//        }) {
//            Text(itemAddButton)
//        }
//    }
//}