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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.team07application.R
import com.example.team07application.relational.property.PropertyWithTenants

@Composable
fun PropertyScreen(
    innerPadding: PaddingValues,
    onTopBarChange: (String, Boolean, (() -> Unit)?) -> Unit,
    property: PropertyWithTenants,
    onBack: () -> Unit) {
    onTopBarChange(property.property.address, true, onBack)
    Column(
        modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background)
    ) {
        PropertyDetails()
        ButtonOptions()
    }
}

@Composable
fun PropertyDetails() {
    Column(
        modifier = Modifier
            .padding(20.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .height(160.dp)
        ) {
            PropertyAddress(modifier = Modifier.weight(0.4f))
            PropertyPicture(modifier = Modifier.weight(0.6f))
        }
    }
}

@Composable
fun PropertyAddress(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxHeight(),
    ) {
        Text("Sheffield", fontSize = 22.sp, color = MaterialTheme.colorScheme.onBackground)
        Text("S10 5RR", fontSize = 22.sp, color = MaterialTheme.colorScheme.onBackground)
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