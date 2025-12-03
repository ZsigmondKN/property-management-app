package com.example.team07application.properties.property.addproperty

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.team07application.LocalNavigator

@Composable
fun AddPropertyScreen(
    propertyId: Long,
    innerPadding: PaddingValues,
    viewModel: AddPropertyViewModel = viewModel()
){
    LaunchedEffect(propertyId) {
        viewModel.loadPropertyDetails(propertyId)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        UtilityBillForm(viewModel)
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtilityBillForm(
    viewModel: AddPropertyViewModel
){
    val navigator = LocalNavigator.current
    var remindMeChecked by remember { mutableStateOf(false) }
    val propertyDetails = viewModel.propertyDetails
    val address = propertyDetails?.property?.address ?: ""
    val postcode = propertyDetails?.property?.postcode ?: ""
    val suppliers = propertyDetails?.utilitySuppliers ?: emptyList()

    var supplierExpanded by remember { mutableStateOf(false) }
    var selectedSupplierName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Text(
            text = "Property",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "$address, $postcode",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Supplier
        Text(
            text = "Supplier",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ExposedDropdownMenuBox(
            expanded = supplierExpanded,
            onExpandedChange = {
                if (suppliers.isNotEmpty()) {
                    supplierExpanded = !supplierExpanded
                }
            }
        ) {
            OutlinedTextField(
                modifier = Modifier
                    .menuAnchor(
                        type = MenuAnchorType.PrimaryEditable,
                        enabled = suppliers.isNotEmpty()
                    )
                    .fillMaxWidth(),
                readOnly = true,
                value = when {
                    suppliers.isEmpty() -> "No suppliers for this property"
                    selectedSupplierName.isNotEmpty() -> selectedSupplierName
                    else -> ""
                },
                onValueChange = {},
                placeholder = {
                    if (suppliers.isNotEmpty()) {
                        Text("Select supplier")
                    }
                },
                enabled = suppliers.isNotEmpty(),
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = supplierExpanded
                    )
                }
            )
            ExposedDropdownMenu(
                expanded = supplierExpanded,
                onDismissRequest = { supplierExpanded = false }
            ) {
                suppliers.forEach { supplier ->
                    DropdownMenuItem(
                        text = { Text(supplier.name)},
                        onClick = {
                            selectedSupplierName = supplier.name
                            supplierExpanded = false
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Amount
        Text(
            text = "Amount (£)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = "",
            onValueChange = {/*TODO*/},
            placeholder = { Text("0.00")},
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Remind me
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Remind me",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = remindMeChecked,
                onCheckedChange = { remindMeChecked = it}
            )
        }
        if (remindMeChecked) {
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = {/*TODO*/}
            ) {
                Text("Select reminder date")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Invoice button
        OutlinedButton(
            onClick = {/*TODO*/},
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.AddCircle,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Attach invoice picture(optional)")
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        horizontalArrangement = Arrangement.End
    ) {
        TextButton(onClick = { navigator.pop()}) {
            Text("Cancel")
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
            onClick = {/*TODO*/},
            enabled = false
        ) {
            Text("Save")
        }
    }
}