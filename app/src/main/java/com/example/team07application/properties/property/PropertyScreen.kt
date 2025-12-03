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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.team07application.R
import com.example.team07application.relational.property.PropertyWithTenantsUtilityBillsAndSuppliers
import com.example.team07application.LocalNavigator
import com.example.team07application.properties.property.addproperty.AddPropertyScreen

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
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit") },
            text = { Text("Edit") },
            confirmButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("OK") }
            }
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    navigator.to(
                        "New Utility Bill",
                        content = { padding ->
                            AddPropertyScreen(
                                propertyId = propertyId,
                                innerPadding = padding
                            )
                        }
                    )
                },
                icon ={
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add Utility Bill"
                    )
                },
                text = { Text("Add Utility Bill")}
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            PropertyDetails(propertyWithTenantsUtilityBillsAndSuppliers)
        }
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
        PropertySuppliers(propertyWithTenantsUtilityBillsAndSuppliers)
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
    propertyWithTenantsUtilityBillsAndSuppliers.property.accessInstructions?.let {
        Text(
            text = it,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun PropertySuppliers(
    propertyWithTenantsUtilityBillsAndSuppliers: PropertyWithTenantsUtilityBillsAndSuppliers
){
    val suppliers = propertyWithTenantsUtilityBillsAndSuppliers.utilitySuppliers
    if (suppliers.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
    ){
        Text(
            text = "Suppliers:",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))

        suppliers.forEach { supplier ->
            Text(
                text = supplier.utilityType,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

