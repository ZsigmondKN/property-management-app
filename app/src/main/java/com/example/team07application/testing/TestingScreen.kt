package com.example.team07application.testing

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.team07application.map.MapPinPicker

@Composable
fun TestingScreen(innerPadding: PaddingValues) {
    var showMapPicker by remember { mutableStateOf(false) }
    var locationText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(innerPadding)
            .padding(16.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Map Pin Picker Demo",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Location input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = locationText,
                onValueChange = { locationText = it },
                label = { Text("Location Coordinates") },
                placeholder = { Text("Tap button to select location") },
                modifier = Modifier.weight(1f),
                readOnly = true,
                singleLine = true
            )

            FilledTonalButton(
                onClick = { showMapPicker = true },
                modifier = Modifier.height(56.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Pick location",
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Click the location button to open the map and drop a pin",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }

    // Conditionally render the MapPinPicker dialog, takes over the screen
    if (showMapPicker) {
        MapPinPicker(
            onLocationSelected = { latitude, longitude ->
                locationText = "Lat: %.5f, Lng: %.5f".format(latitude, longitude)
                showMapPicker = false
            },
            onDismiss = {
                showMapPicker = false
            }
        )
    }
}