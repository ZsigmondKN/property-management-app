package com.example.team07application.properties.list

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Location
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.team07application.AppDatabase
import com.example.team07application.LocalLocationViewModel
import com.example.team07application.LocalNavigator
import com.example.team07application.map.MapPinPicker
import com.example.team07application.properties.data.Property
import com.example.team07application.properties.property.PropertyScreen
import com.example.team07application.properties.property.PropertyViewModel
import com.example.team07application.relational.property.PropertyWithTenantsUtilityBillsAndSuppliers
import com.example.team07application.location.LatLon
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PropertyListScreen(modifier: Modifier = Modifier) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val uiScope = rememberCoroutineScope()

    val locationViewModel = LocalLocationViewModel.current
    val userLatLon by locationViewModel.latLon.collectAsState(initial = null)

    val listVm: PropertyListViewModel = viewModel()
    val properties by listVm.propertyWithTenantsUtilityBillsAndSuppliers
    val loading by listVm.loading

    LaunchedEffect(Unit) { listVm.refreshProperties(userLatLon) }
    LaunchedEffect(userLatLon) { listVm.refreshProperties(userLatLon) }

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            if (loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                PropertiesList(
                    propertiesWithTenants = properties,
                    userLatLon = userLatLon,
                    onPropertyClick = { pwt ->
                        navigator.to(
                            pwt.property.address,
                            content = { padding ->
                                val propertyVm: PropertyViewModel = viewModel()
                                PropertyScreen(
                                    propertyId = pwt.property.id,
                                    propertyViewModel = propertyVm,
                                    modifier = Modifier.padding(padding)
                                )
                            }
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            Button(
                onClick = {
                    navigator.to(
                        "Add Property",
                        content = { padding ->
                            AddPropertyPage(
                                modifier = Modifier.padding(padding),
                                onDismiss = { navigator.pop() },
                                onAdd = { property ->
                                    CoroutineScope(Dispatchers.IO).launch {
                                        try {
                                            AppDatabase.getDatabase(context).propertyDao().insert(property)
                                            // optional verification read
                                            val all = AppDatabase.getDatabase(context).propertyDao().getAllProperties()
                                            // request refresh and navigate back on main thread
                                            uiScope.launch {
                                                listVm.refreshProperties(userLatLon)
                                                navigator.pop()
                                            }
                                        } catch (_: Throwable) {
                                            uiScope.launch {
                                                // best-effort: refresh and pop even on error
                                                listVm.refreshProperties(userLatLon)
                                                navigator.pop()
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .size(48.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
            }
        }
    }
}

@Composable
fun PropertiesList(
    propertiesWithTenants: List<PropertyWithTenantsUtilityBillsAndSuppliers>,
    userLatLon: LatLon?,
    onPropertyClick: (PropertyWithTenantsUtilityBillsAndSuppliers) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        if (propertiesWithTenants.isEmpty()) {
            item { Text(text = "No properties found", modifier = Modifier.padding(16.dp)) }
        } else {
            items(propertiesWithTenants) { pwt ->
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp, 10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    onClick = { onPropertyClick(pwt) },
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val distanceText = distanceTextFor(pwt, userLatLon)
                        Text(
                            text = distanceText,
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )

                        Text(
                            text = pwt.property.address,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = "Postcode: ${pwt.property.postcode}",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        if (pwt.tenants.isEmpty()) {
                            Text(text = "No tenants", modifier = Modifier.padding(top = 4.dp))
                        } else {
                            pwt.tenants.forEach { tenant ->
                                Text(
                                    text = "- ${tenant.name}",
                                    modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                                )
                            }
                        }
                    }
                }
                Divider(modifier = Modifier.padding(vertical = 8.dp))
            }
        }
    }
}

@Composable
fun AddPropertyPage(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    onAdd: (Property) -> Unit
) {
    val context = LocalContext.current

    var address by remember { mutableStateOf("") }
    var postcode by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var imagePath by remember { mutableStateOf<String?>(null) }
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }

    var showMapPicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val takeFlags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(it, takeFlags)
            } catch (_: Exception) { /* ignore */ }
            imagePath = it.toString()
        }
    }

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Address") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = postcode,
                onValueChange = { postcode = it },
                label = { Text("Postcode") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = instructions,
                onValueChange = { instructions = it },
                label = { Text("Access Instructions (optional)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = { imagePickerLauncher.launch("image/*") }) {
                    Text("Select image")
                }
                Text(
                    text = imagePath?.let { Uri.parse(it).lastPathSegment ?: it } ?: "No image selected",
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
            }

            imagePath?.let { path ->
                Spacer(modifier = Modifier.height(8.dp))
                UriImage(
                    uri = Uri.parse(path),
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentDescription = "Selected image preview"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (latitude != null && longitude != null)
                    "Coords: Lat: %.5f, Lng: %.5f".format(latitude, longitude)
                else "No coordinates selected",
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { showMapPicker = true }) { Text("Pick on map") }

            Spacer(modifier = Modifier.weight(1f))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Cancel")
                }
                Button(onClick = {
                    if (address.isBlank() || postcode.isBlank()) {
                        validationError = "Address and postcode are required"
                        return@Button
                    }
                    val property = Property(
                        address = address.trim(),
                        postcode = postcode.trim(),
                        accessInstructions = instructions.ifBlank { null },
                        imagePath = imagePath ?: "",
                        longitude = longitude,
                        latitude = latitude
                    )
                    onAdd(property)
                }, modifier = Modifier.weight(1f)) {
                    Text("Add")
                }
            }

            validationError?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = it, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
            }
        }
    }

    if (showMapPicker) {
        MapPinPicker(
            onLocationSelected = { lat, lng ->
                latitude = lat
                longitude = lng
                showMapPicker = false
            },
            onDismiss = {
                showMapPicker = false
            }
        )
    }
}

@Composable
fun UriImage(
    uri: Uri?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val context = LocalContext.current

    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = uri) {
        if (uri == null) {
            value = null
            return@produceState
        }
        value = withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    bitmap?.let {
        Image(bitmap = it.asImageBitmap(), contentDescription = contentDescription, modifier = modifier)
    }
}

private fun distanceTextFor(
    pwt: PropertyWithTenantsUtilityBillsAndSuppliers,
    userLatLon: LatLon?
): String {
    val uLat = userLatLon?.lat
    val uLon = userLatLon?.lon
    val pLat = pwt.property.latitude
    val pLon = pwt.property.longitude

    if (uLat == null || uLon == null) return "User location unavailable"
    if (pLat == null || pLon == null) return "Property location unavailable"

    val userLoc = Location("user").apply {
        latitude = uLat
        longitude = uLon
    }
    val meters = distanceMeters(userLoc, pLat, pLon)
    return "${formatDistanceMiles(meters)}"
}

private fun distanceMeters(userLoc: Location, propLat: Double, propLon: Double): Double {
    val propLoc = Location("property").apply {
        latitude = propLat
        longitude = propLon
    }
    return userLoc.distanceTo(propLoc).toDouble()
}

private fun formatDistanceMiles(meters: Double): String {
    val oneMileMeters = 1609.344
    val miles = meters / oneMileMeters
    return String.format("%.1f mi", miles)
}