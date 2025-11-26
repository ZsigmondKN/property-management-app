package com.example.team07application.properties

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.team07application.R
import com.example.team07application.relational.property.PropertyWithTenants
import com.example.team07application.relational.property.PropertyWithTenantsUtilityBillsAndSuppliers
import com.example.team07application.LocalNavigator

@Composable
fun PropertyScreen(
    property: PropertyWithTenantsUtilityBillsAndSuppliers,
    modifier: Modifier = Modifier
) {
    val navigator = LocalNavigator.current
    var showEditDialog by remember { mutableStateOf(false) }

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background)
    ) {
        PropertyDetails(property)
        ButtonOptions()
    }
}

@Composable
fun PropertyDetails(property: PropertyWithTenantsUtilityBillsAndSuppliers) {
    Column(
        modifier = Modifier
            .padding(20.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .height(160.dp)
        ) {
            PropertyAddress(postcode = property.property.postcode, modifier = Modifier.weight(0.4f))
            PropertyPicture(modifier = Modifier.weight(0.6f))
        }
    }
}

@Composable
fun PropertyAddress(postcode: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxHeight(),
    ) {
        Text(postcode, fontSize = 22.sp, color = MaterialTheme.colorScheme.onBackground)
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
        Button(
            onClick = { /* Handle click */ },
            contentPadding = PaddingValues(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            content = {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "Directions"
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Directions")
            }
        )
//        AlertDialog(
//            onDismissRequest = { /* Handle click */ },
//            title = { Text("Directions to Property") },
//            text = { DirectionToProperty() },
//            confirmButton = {
//                TextButton(onClick = { /* Handle click */ }) {
//                    Text("Close")
//                }
//            },
//            shape = RoundedCornerShape(16.dp)
//        )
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

//@Composable
//fun DirectionToProperty() {
//    Text(
//        text = "The property is located at the turn in the road with a slight elevation and a low " +
//                "stone wall. \n\nCommunal parking available.",
//        color = MaterialTheme.colorScheme.onBackground,
//        fontSize = 18.sp
//    )
//}

@Composable
fun ButtonOptions() {
    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(20.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            ButtonOption(
                text = "View Tenants",
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Person
            )
            ButtonOption(
                text = "Email Tenants",
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.MailOutline
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            ButtonOption(
                text = "View Utilities",
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Build
            )
            ButtonOption(
                text = "View Bills",
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.AccountBox
            )
        }
    }
}

@Composable
fun ButtonOption(text: String, modifier: Modifier = Modifier, icon: ImageVector) {
    Button(
        onClick = { /* TODO */ },
        modifier = modifier.fillMaxSize(),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                modifier = Modifier.size(50.dp),
                contentDescription = "Edit property page"
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = text,
                color = MaterialTheme.colorScheme.onSecondary,
                fontSize = 16.sp
            )
        }
    }
}