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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.team07application.LocalLocationViewModel
import com.example.team07application.LocalNavigator
import com.example.team07application.R
import com.example.team07application.map.MapPinPicker
import com.example.team07application.properties.data.Property
import com.example.team07application.properties.property.PropertyScreen
import com.example.team07application.properties.property.PropertyViewModel
import com.example.team07application.relational.property.PropertyWithTenantsUtilityBillsAndSuppliers
import com.example.team07application.location.LatLon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CoroutineScope
import android.util.Log
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.ui.text.font.FontWeight

private const val LOG_TAG = "PropList"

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

    LaunchedEffect(listVm) {
        listVm.insertedPropertyId.collect { insertedId ->
            Log.d(LOG_TAG, "collector: received insertedPropertyId=$insertedId")
            Log.d(LOG_TAG, "collector: ignoring navigation; list should already be refreshed")
        }
    }

    LaunchedEffect(Unit) { listVm.refreshProperties(userLatLon) }
    LaunchedEffect(userLatLon) { listVm.refreshProperties(userLatLon) }

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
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

            // Add property button
            Button(
                onClick = {
                    navigator.to(
                        "Add Property",
                        content = { padding ->
                            AddPropertyPage(
                                modifier = Modifier.padding(padding),
                                onDismiss = { navigator.pop() },
                                onAdd = { property ->
                                    Log.d(LOG_TAG, "onAdd: Add pressed for address='${property.address}', postcode='${property.postcode}'")

                                    val bgScope = CoroutineScope(Dispatchers.IO)

                                    bgScope.launch {
                                        try {
                                            Log.d(LOG_TAG, "onAdd (IO): starting direct DB insert")

                                            val dao = com.example.team07application.AppDatabase.getDatabase(context).propertyDao()
                                            dao.insert(property)

                                            val all = dao.getAllProperties()
                                            val last = all.lastOrNull()
                                            val insertedId = last?.id ?: -1L
                                            Log.d(LOG_TAG, "onAdd (IO): DB read-back count=${all.size}, lastId=$insertedId, lastAddress=${last?.address}")

                                            withContext(Dispatchers.Main) {
                                                Log.d(LOG_TAG, "onAdd (MAIN): calling listVm.refreshProperties()")
                                                listVm.refreshProperties(userLatLon)

                                                Log.d(LOG_TAG, "onAdd (MAIN): popping Add page")
                                                navigator.pop()

                                                Log.d(LOG_TAG, "onAdd (MAIN): finished add flow; returned to list")
                                            }
                                        } catch (e: Throwable) {
                                            Log.d(LOG_TAG, "onAdd (IO): exception during insert/readback: ${e.message}")
                                            withContext(Dispatchers.Main) {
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
                // Each row: fixed image column on the left, content column on the right
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        disabledContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        disabledContentColor = MaterialTheme.colorScheme.onSecondaryContainer ),
                    onClick = { onPropertyClick(pwt) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left image column (fixed size)
                        val imageSize = 72.dp
                        val imageModifier = Modifier
                            .size(imageSize)
                            .clip(RoundedCornerShape(8.dp))

                        if (!pwt.property.imagePath.isNullOrBlank()) {
                            UriImage(
                                uri = Uri.parse(pwt.property.imagePath),
                                modifier = imageModifier,
                                contentDescription = "Property image"
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.property_picture_placeholder),
                                contentDescription = "Placeholder property image",
                                modifier = imageModifier
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Right content column
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = pwt.property.address,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (distanceTextFor(pwt, userLatLon) != "No Location") {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                        shape = RoundedCornerShape(40),
                                        ) {
                                        // Distance
                                        Text(
                                            text = distanceTextFor(pwt, userLatLon),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(6.dp),
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Postcode: ${pwt.property.postcode}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(4.dp))


                            Spacer(modifier = Modifier.height(6.dp))

                            // Tenants
                            if (pwt.tenants.isEmpty()) {
                                Text(text = "No tenants", style = MaterialTheme.typography.bodySmall)
                            } else {
                                pwt.tenants.forEach { tenant ->
                                    Text(
                                        text = "- ${tenant.name}",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                                    )
                                }
                            }
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next")
                        }
                    }
                }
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
                    style = MaterialTheme.typography.bodySmall,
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
                Text(text = it, color = MaterialTheme.colorScheme.error)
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

    if (uLat == null || uLon == null) return "No Location"
    if (pLat == null || pLon == null) return "No Location"

    val userLoc = Location("user").apply {
        latitude = uLat
        longitude = uLon
    }
    val meters = distanceMeters(userLoc, pLat, pLon)
    return formatDistanceMiles(meters)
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