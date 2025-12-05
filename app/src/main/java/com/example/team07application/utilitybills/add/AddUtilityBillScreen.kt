package com.example.team07application.utilitybills.add

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.team07application.LocalNavigator
import com.example.team07application.utilitybills.add.AddUtilityBillViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddUtilityBillScreen(
    viewModel: AddUtilityBillViewModel,
    availableProperties: List<Pair<Long, String>>,
    availableSuppliers: List<Pair<Long, String>>,
    prefilledPropertyId: Long? = null,
    onSaved: () -> Unit = {}
) {
    val navigator = LocalNavigator.current

    var amountField by remember { mutableStateOf("") }
    var reminderEnabled by remember { mutableStateOf(false) }
    var expandedProperty by remember { mutableStateOf(false) }
    var expandedSupplier by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.setPrefilledProperty(prefilledPropertyId)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        ExposedDropdownMenuBox(
            expanded = expandedProperty,
            onExpandedChange = { expandedProperty = !expandedProperty }
        ) {
            TextField(
                value = availableProperties.firstOrNull { it.first == viewModel.propertyId }?.second
                    ?: "Select Property",
                onValueChange = {},
                label = { Text("Property") },
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedProperty) },
                modifier = Modifier.fillMaxWidth()
            )

            DropdownMenu(
                expanded = expandedProperty,
                onDismissRequest = { expandedProperty = false }
            ) {
                availableProperties.forEach { (id, label) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            viewModel.propertyId = id
                            expandedProperty = false
                        }
                    )
                }
            }
        }

        ExposedDropdownMenuBox(
            expanded = expandedSupplier,
            onExpandedChange = { expandedSupplier = !expandedSupplier }
        ) {
            TextField(
                value = availableSuppliers.firstOrNull { it.first == viewModel.utilitySupplierId }?.second
                    ?: "Select Supplier",
                onValueChange = {},
                label = { Text("Utility Supplier") },
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedSupplier) },
                modifier = Modifier
                    .fillMaxWidth()
            )

            DropdownMenu(
                expanded = expandedSupplier,
                onDismissRequest = { expandedSupplier = false }
            ) {
                availableSuppliers.forEach { (id, label) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            viewModel.utilitySupplierId = id
                            expandedSupplier = false
                        }
                    )
                }
            }
        }

        TextField(
            modifier = Modifier.fillMaxWidth(),
            value = amountField,
            onValueChange = { amountField = it },
            label = { Text("Amount Due: £") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )

        OutlinedButton(
            onClick = { /* TODO open date picker */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.DateRange, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text("Date Issued: ${viewModel.issueDate}")
        }

        Row {
            Checkbox(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
            Text("Set Reminder")
        }

        if (reminderEnabled) {
            OutlinedButton(
                onClick = { /* TODO open reminder date picker */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Select Reminder Date")
            }
        }

        OutlinedButton(
            onClick = { /* TODO image picker */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text("Attach Invoice Image")
        }


        Spacer(modifier = Modifier.height(20.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = viewModel.isValid(),
            onClick = {
                viewModel.amount = amountField

                viewModel.save {
                    onSaved()
                    navigator.pop()
                }
            }
        ) {
            Text("Save Bill")
        }
    }
}