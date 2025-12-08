package com.example.team07application.properties.list

import android.location.Location
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * PropertyListScreen
 *
 * - Small "+" box bottom-right opens AddPropertyDialog (uses MapPinPicker for coords)
 * - Sorts properties by distance to user location (if available)
 * - Shows distance above the address; displays a message if user or property location is unavailable
 * - Distances shown in miles with one decimal place (e.g., "0.5 mi", "2.3 mi")
 */
@Composable
fun PropertyListScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val scope = rememberCoroutineScope()

    // LocationViewModel provided via CompositionLocal in MainActivity
    val locationViewModel = LocalLocationViewModel.current
    val userLatLon by locationViewModel.latLon.collectAsState(initial = null)

    var properties by remember { mutableStateOf<List<PropertyWithTenantsUtilityBillsAndSuppliers>>(emptyList()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }

    fun refreshProperties() {
        scope.launch {
            val db = AppDatabase.getDatabase(context)
            val props = withContext(Dispatchers.IO) { db.propertyDao().getAllProperties() }
            val list = props.mapNotNull { prop ->
                withContext(Dispatchers.IO) { db.propertyDao().getPropertyWithTenantsUtilityBillsAndSuppliers(prop.id) }
            }
            properties = sortByDistance(list, userLatLon)
            loading = false
        }
    }

    LaunchedEffect(Unit) { refreshProperties() }
    LaunchedEffect(userLatLon) { properties = sortByDistance(properties, userLatLon) }

    Box(modifier = modifier.fillMaxSize()) {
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
                                propertyWithTenantsUtilityBillsAndSuppliers = pwt,
                                propertyViewModel = propertyVm,
                                propertyId = pwt.property.id,
                                modifier = Modifier.padding(padding)
                            )
                        }
                    )
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Add property button (+) in bottom right
        Button(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .size(48.dp),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(0.dp)
        ) { Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Add") }
    }

    if (showAddDialog) {
        AddPropertyDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { property ->
                showAddDialog = false
                scope.launch {
                    val db = AppDatabase.getDatabase(context)
                    withContext(Dispatchers.IO) { db.propertyDao().insert(property) }
                    refreshProperties()
                }
            }
        )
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
                        // Distance or message
                        val distanceText = distanceTextFor(pwt, userLatLon)
                        Text(
                            text = distanceText,
                            style = MaterialTheme.typography.bodySmall,
                        )

                        // Address
                        Text(text = pwt.property.address)

                        // Postcode
                        Text(
                            text = "Postcode: ${pwt.property.postcode}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        // Tenants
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
fun AddPropertyDialog(
    onDismiss: () -> Unit,
    onAdd: (Property) -> Unit
) {
    var address by remember { mutableStateOf("") }
    var postcode by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var imagePath by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }

    var showMapPicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                if (address.isBlank() || postcode.isBlank()) {
                    validationError = "Address and postcode are required"
                    return@TextButton
                }
                val property = Property(
                    address = address.trim(),
                    postcode = postcode.trim(),
                    accessInstructions = instructions.ifBlank { null },
                    imagePath = imagePath,
                    longitude = longitude,
                    latitude = latitude
                )
                onAdd(property)
            }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Add Property") },
        text = {
            Column {
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = postcode, onValueChange = { postcode = it }, label = { Text("Postcode") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("Access Instructions (optional)") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
//                OutlinedTextField(value = imagePath, onValueChange = { imagePath = it }, label = { Text("Image path (optional)") }, modifier = Modifier.fillMaxWidth())
//                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (latitude != null && longitude != null)
                        "Coords: Lat: %.5f, Lng: %.5f".format(latitude, longitude)
                    else "No coordinates selected",
                    modifier = Modifier.padding(top = 4.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { showMapPicker = true }) { Text("Pick on map") }
                validationError?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    )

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

private fun sortByDistance(
    list: List<PropertyWithTenantsUtilityBillsAndSuppliers>,
    userLatLon: LatLon?
): List<PropertyWithTenantsUtilityBillsAndSuppliers> {
    val uLat = userLatLon?.lat
    val uLon = userLatLon?.lon
    if (uLat == null || uLon == null) return list // no user location -> keep current order

    val userLoc = Location("user").apply {
        latitude = uLat
        longitude = uLon
    }

    return list.sortedWith(compareBy { pwt ->
        val pLat = pwt.property.latitude
        val pLon = pwt.property.longitude
        if (pLat != null && pLon != null) {
            distanceMeters(userLoc, pLat, pLon)
        } else {
            Double.POSITIVE_INFINITY
        }
    })
}

private fun distanceMeters(userLoc: Location, propLat: Double, propLon: Double): Double {
    val propLoc = Location("property").apply {
        latitude = propLat
        longitude = propLon
    }
    return userLoc.distanceTo(propLoc).toDouble() // meters given, must be converted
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

private fun formatDistanceMiles(meters: Double): String {
    val oneMileMeters = 1609.344
    val miles = meters / oneMileMeters
    return String.format("%.1f mi", miles)
}