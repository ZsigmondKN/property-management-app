package com.example.team07application.utilitybills.add

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.team07application.AppDatabase
import com.example.team07application.properties.data.Property
import com.example.team07application.utilitybills.data.UtilityBill
import com.example.team07application.utilitysuppliers.data.UtilitySupplier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val dateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd MMMM yyyy")
        .withZone(ZoneId.systemDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddUtilityBillDialog(
    prefilledPropertyId: Long? = null,
    onDismiss: () -> Unit,
    onSaved: () -> Unit,
    billsViewModelRefresh: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = AppDatabase.getDatabase(context)

    var properties by remember { mutableStateOf<List<Property>>(emptyList()) }
    var loadingLookups by remember { mutableStateOf(true) }
    var suppliers by remember { mutableStateOf<List<UtilitySupplier>>(emptyList()) }

    var selectedPropertyId by remember { mutableStateOf(prefilledPropertyId) }
    var expandedProperty by remember { mutableStateOf(false) }
    var selectedProperty by remember { mutableStateOf<Property?>(null)}

    var selectedSupplier by remember { mutableStateOf<UtilitySupplier?>(null) }
    var expandedSupplier by remember { mutableStateOf(false) }

    var amountText by remember { mutableStateOf("") }
    var issueDate by remember { mutableStateOf(Instant.now()) }
    var reminderEnabled by remember { mutableStateOf(false) }
    var reminderDate by remember { mutableStateOf<Instant?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        loadingLookups = true
        withContext(Dispatchers.IO) {
            val propertyList = db.propertyDao().getAllProperties()
            val supplierList = db.utilitySupplierDao().getAllUtilitySuppliers()


            withContext(Dispatchers.Main) {
                properties = propertyList
                suppliers = supplierList
                loadingLookups = false
            }
        }
    }
    if (showDatePicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    reminderDate = state.selectedDateMillis?.let {
                        Instant.ofEpochMilli(it)
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = state)
        }
    }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("Add Utility Bill") },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (loadingLookups) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    return@Column
                }
                // Properties
                if (prefilledPropertyId == null) {
                    ExposedDropdownMenuBox(
                        expanded = expandedProperty,
                        onExpandedChange = { expandedProperty = !expandedProperty }
                    ) {
                        TextField(
                            value = selectedProperty?.address ?: "Select Property",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Property") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedProperty) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = expandedProperty, onDismissRequest = { expandedProperty = false }) {
                            properties.forEach { property ->
                                DropdownMenuItem(
                                    text = { Text(property.address) },
                                    onClick = {
                                        selectedProperty = property
                                        selectedPropertyId = property.id
                                        expandedProperty = false
                                    }
                                )
                            }
                        }
                    }
                }
                else {
                    val prefilledProperty = properties.firstOrNull { it.id == prefilledPropertyId }

                    OutlinedTextField(
                        value = prefilledProperty?.address ?: "Selected Property",
                        onValueChange = {},
                        enabled = false,
                        label = { Text("Property") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    LaunchedEffect(prefilledProperty) {
                        selectedProperty = prefilledProperty
                        selectedPropertyId = prefilledProperty?.id
                    }
                }
                // Supplier Select
                ExposedDropdownMenuBox(
                    expanded = expandedSupplier,
                    onExpandedChange = { expandedSupplier = !expandedSupplier }
                ) {
                    TextField(
                        value = selectedSupplier?.name ?: "Select Supplier",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Utility Supplier") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedSupplier) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedSupplier,
                        onDismissRequest = { expandedSupplier = false }
                    ) {
                        suppliers.forEach { supplier ->
                            DropdownMenuItem(
                                text = { Text(supplier.name) },
                                onClick = {
                                    selectedSupplier = supplier
                                    expandedSupplier = false
                                }
                            )
                        }
                    }
                }

                // Amount Due Input
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount Due £") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Add a date picker later
                Text("Issue date: ${dateFormatter.format(issueDate)}")


                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = reminderEnabled, onCheckedChange = { checked ->
                        reminderEnabled = checked
                        if (!checked) reminderDate = null
                    })
                    Text("Set Reminder")
                }
                if (reminderEnabled) {
                    OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            reminderDate?.let { dateFormatter.format(it) }
                                ?: "Select Reminder Date"
                        )
                    }
                }

                // image picker
                InvoiceContentPermission { uri ->
                    imageUri = uri
                }

                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    errorMessage = null
                    if (saving) return@TextButton
                    if (selectedPropertyId == null) {
                        errorMessage = "Please select a property"
                        return@TextButton
                    }
                    if (selectedSupplier == null) {
                        errorMessage = "Please select a utility supplier"
                        return@TextButton
                    }
                    val amount = amountText.toDoubleOrNull()
                    if (amount == null) {
                        errorMessage = "Enter a valid amount"
                        return@TextButton
                    }

                    saving = true
                    scope.launch {
                        try {
                            withContext(Dispatchers.IO) {
                                val bill = UtilityBill(
                                    propertyId = selectedPropertyId!!,
                                    amount = amount,
                                    utilitySupplierId = selectedSupplier?.id
                                        ?: throw IllegalStateException("Supplier not selected"),
                                    issueDate = issueDate,
                                    remindMeDate = if (reminderEnabled) reminderDate else null,
                                    imageAttachmentPath = imageUri?.toString()
                                )
                                db.billDao().insert(bill)
                            }
                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "Bill added", Toast.LENGTH_SHORT).show()
                                billsViewModelRefresh?.invoke()
                                onSaved()
                                onDismiss()
                            }
                        } catch (t: Throwable) {
                            withContext(Dispatchers.Main) {
                                errorMessage = "Save failed: ${t.message ?: t.toString()}"
                            }
                        } finally {
                            saving = false
                        }
                    }
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = { if (!saving) onDismiss() }) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun InvoiceContentPermission(onImageSelected: (Uri?) -> Unit) {
    var imageUri by remember {
        mutableStateOf<Uri?>(null)
    }
    val context = LocalContext.current
    val bitmap = remember {
        mutableStateOf<Bitmap?>(null)
    }
    val launcher = rememberLauncherForActivityResult(contract =
        ActivityResultContracts.GetContent()) { uri: Uri? ->
        imageUri = uri
        onImageSelected(uri)
    }
    // access gallery for invoice upload
    Column() {
        Button(onClick = {
            launcher.launch("image/*")
        }) {
            Text("Add Invoice")
        }
        Spacer(modifier = Modifier.height(12.dp))

        imageUri?.let {
            val source = ImageDecoder
                .createSource(context.contentResolver, it)
            bitmap.value = ImageDecoder.decodeBitmap(source)


            bitmap.value?.let { btm ->
                Image(bitmap = btm.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .size(200.dp)
                )
            }
        }
    }
}

