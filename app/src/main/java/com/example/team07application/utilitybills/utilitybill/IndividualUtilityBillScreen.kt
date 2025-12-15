package com.example.team07application.utilitybills.utilitybill


import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.team07application.LocalNavigator
import com.example.team07application.relational.bill.UtilityBillWithTenantsBills
import com.example.team07application.tenant.data.Tenant
import com.example.team07application.utilitysuppliers.data.UtilitySupplier
import com.example.team07application.notifications.UtilityReminderScheduler
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

@Composable
fun IndividualUtilityBillScreen(
    innerPadding: PaddingValues,
    billWithTenants: UtilityBillWithTenantsBills,
    viewModel: IndividualUtilityBillViewModel = viewModel()
) {
    var deleteWarning by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf(false) }
    val navigator = LocalNavigator.current
    val bill = billWithTenants.bill
    val propertyId = billWithTenants.bill.propertyId

    val context = LocalContext.current

    var remindMeMillis by remember(bill.id) {
        mutableStateOf(bill.remindMeDate?.toEpochMilli())
    }

    val postNotifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            remindMeMillis?.let { millis ->
                UtilityReminderScheduler.schedule(
                    context = context,
                    utilityBillId = bill.id,
                    remindAtMillis = millis,
                    title = "Utility bill reminder",
                    text = "Reminder for bill #${bill.id}"
                )
            }
        }
    }
    var imagePath by remember(bill.id) {
        mutableStateOf(bill.imageAttachmentPath)
    }
    var amountText by remember(bill.id) {
        mutableStateOf(bill.amount.toString())
    }
    val currentBillAmount = amountText.toDoubleOrNull() ?: bill.amount

    var selectedSupplierId by remember(bill.id) {
        mutableLongStateOf(bill.utilitySupplierId)
    }

    var latestAmounts by remember(bill.id) {
        mutableStateOf<Map<Long, Double>>(emptyMap())
    }
    var latestDueDates by remember(bill.id){
        mutableStateOf<Map<Long, Long?>>(emptyMap())
    }
    var notesText by remember(bill.id) {
        mutableStateOf(bill.notes ?: "")
    }
    LaunchedEffect(propertyId) {
        viewModel.loadTenantsForProperty(propertyId)
    }
    LaunchedEffect(isEditing) {
        navigator.hasPendingChanges = isEditing
        navigator.updateTopButton(
            topButtons = {
                // Edit button
                IconButton(
                    onClick = {
                        if (isEditing) {
                            amountText = bill.amount.toString()
                            remindMeMillis = bill.remindMeDate?.toEpochMilli()
                            imagePath = bill.imageAttachmentPath
                            selectedSupplierId = bill.utilitySupplierId
                            notesText = bill.notes ?: ""
                        }
                        isEditing = !isEditing
                    }
                ) {
                    Icon(
                        imageVector = if (isEditing) Icons.Default.Cancel else Icons.Default.Edit,
                        contentDescription = if (isEditing) "Cancel" else "Edit"
                    )
                }
                // Delete button

                IconButton(
                    onClick = { deleteWarning = true}
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete utility bill"
                    )
                }
            }
        )
    }
    val propertyTenants = viewModel.propertyTenants
    val propertySuppliers = viewModel.propertySuppliers
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            item {
                UtilityBillInfo(
                    billWithTenants,
                    isEditing = isEditing,
                    remindMeMillis = remindMeMillis,
                    imagePath = imagePath,
                    amountText = amountText,
                    suppliers = propertySuppliers,
                    selectedSupplierId = selectedSupplierId,
                    onAmountChange = {amountText = it},
                    onSupplierChange = { selectedSupplierId = it},
                    notesText = notesText,
                    onNotesChange = { notesText = it },
                    onReminderDateChanged = { millis -> remindMeMillis = millis },
                    onImagePathChanged = { path -> imagePath = path }
                )
            }
            item {
                TenantSlidersSection(
                    billWithTenants,
                    propertyTenants = propertyTenants,
                    isEditing = isEditing,
                    billAmount = currentBillAmount,
                    onSharesChanged = {amounts, dueDates ->
                        latestAmounts = amounts
                        latestDueDates = dueDates
                    },
                    onTenantPaidChange = { tenantId, isPaid ->
                        viewModel.updateTenantPaidStatus(
                            billId = bill.id,
                            tenantId = tenantId,
                            isPaid = isPaid
                        )
                    }
                )
            }
        }
        if (isEditing) {
            FloatingActionButton(
                onClick = {viewModel.saveChange(
                    billId = bill.id,
                    amounts = latestAmounts,
                    dueDatesMillis = latestDueDates,
                    remindMeMillis = remindMeMillis,
                    imagePath = imagePath,
                    amount = currentBillAmount,
                    supplierId = selectedSupplierId,
                    notes = notesText,
                    onComplete = {
                        //remind me notification
                        if (remindMeMillis == null){
                            UtilityReminderScheduler.cancel(context, bill.id)
                            navigator.hasPendingChanges = false
                            navigator.pop()
                            return@saveChange
                        }

                        val supplierName = propertySuppliers
                            .firstOrNull { it.id == selectedSupplierId }
                            ?.name ?: "Utility supplier"

                        val address = viewModel.propertyAddress ?: "your property"

                        val notificationText = "Has ${supplierName} Bill at ${address} been paid?"

                        val needsPermission = Build.VERSION.SDK_INT >= 33
                        val hasPermission =
                            !needsPermission || ContextCompat.checkSelfPermission(
                                context, Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED

                        val testMillis = System.currentTimeMillis() + 30_000

                        if (hasPermission) {
                            UtilityReminderScheduler.schedule(
                                context = context,
                                utilityBillId = bill.id,
                                remindAtMillis = remindMeMillis!!,
                                title = "Utility bill reminder",
                                text = notificationText
                            )
                            navigator.hasPendingChanges = false
                            navigator.pop()
                        } else {
                            postNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            navigator.hasPendingChanges = false
                            navigator.pop()
                        }
                    }
                )
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = "Save")
            }
        }

    }
    if (deleteWarning) {
        AlertDialog(
            onDismissRequest = { deleteWarning = false},
            title = { Text("Delete utility bill?")},
            text = {
                Text("Are you sure you want to delete this utility bill? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteWarning = false
                        viewModel.deleteBill(bill.id)
                        navigator.pop()
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteWarning = false }) {
                    Text("Cancel")
                }
            }
        )

    }

}

@Composable
fun UtilityBillInfo(
    billWithTenants: UtilityBillWithTenantsBills,
    isEditing: Boolean,
    remindMeMillis: Long?,
    imagePath: String?,
    amountText: String,
    suppliers: List<UtilitySupplier>,
    selectedSupplierId: Long?,
    onAmountChange: (String) -> Unit,
    onSupplierChange: (Long) -> Unit,
    notesText: String,
    onNotesChange: (String) -> Unit,
    onReminderDateChanged: (Long?) -> Unit,
    onImagePathChanged: (String?) -> Unit
) {
    val bill = billWithTenants.bill
    var showModal by remember { mutableStateOf(false)}

    val reminderLabel = remindMeMillis?.let { convertMillisToDate(it)} ?: "Add reminder date"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Bill Amount & Supplier
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {if (isEditing) onAmountChange(it)},
                    enabled = isEditing,
                    readOnly = !isEditing,
                    label = { Text("Amount (£)" ) },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(16.dp))
                SupplierDropdown(
                    suppliers = suppliers,
                    selectedSupplierId = selectedSupplierId,
                    isEditing = isEditing,
                    onSupplierSelected = onSupplierChange,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Remind me date
        Card(
            modifier = Modifier.fillMaxWidth()
                .clickable(enabled = isEditing) {
                    showModal = true
                },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Add reminder date",
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = reminderLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                    )
                    Text(
                        text = "Remind me date, Optional",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Date picker dialog
        if (showModal) {
            DatePickerModal(
                onDateSelected = { millis ->
                    val nine = atNineAm(millis)
                    val testMillis = System.currentTimeMillis() + 10_000
                    android.util.Log.d("REMINDER_TEST", "Picked=${Date(millis)} -> Scheduled=${Date(nine)}")
                    onReminderDateChanged(atNineAm(millis))
                    showModal = false
                },
                onDismiss = { showModal = false }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Invoice
        InvoiceSection(
            billId = bill.id,
            isEditing = isEditing,
            currentImagePath = imagePath,
            onImageSaved = { savedPath ->
                onImagePathChanged(savedPath)
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Notes",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = notesText,
                    onValueChange = { if (isEditing) onNotesChange(it) },
                    enabled = isEditing,
                    readOnly = !isEditing,
                    label = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false
                )
            }
        }
    }
}

@Composable
fun InvoiceSection(
    billId: Long,
    isEditing: Boolean,
    currentImagePath: String?,
    onImageSaved: (String?) -> Unit
) {
    val context = LocalContext.current

    var imagePath by remember(billId, currentImagePath) {
        mutableStateOf(currentImagePath)
    }
    var showFullImage by remember { mutableStateOf(false)}
    val bitmap = remember(imagePath) {
        imagePath?.let { BitmapFactory.decodeFile(it) }
    }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = saveImageToInternalStorage(context, uri, billId)
            imagePath = savedPath
            onImageSaved(savedPath)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = bitmap != null) {
                    if (bitmap != null) {
                        showFullImage = true
                    }
                },
            shape = MaterialTheme.shapes.medium
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Invoice image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                } else {
                    Text(
                        text = "No invoice attached",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }

                if (isEditing) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        //Remove invoice button
                        if (imagePath != null) {
                            TextButton(
                                onClick = {
                                    try {
                                        File(imagePath!!).delete()
                                    } catch (_: Exception) {

                                    }

                                    imagePath = null
                                    onImageSaved(null)
                                }
                            ) {
                                Text("Remove invoice")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Button(
                            onClick = { launcher.launch("image/*")}
                        ) {
                            Text(if (imagePath == null) "Add invoice" else "Replace invoice")
                        }
                    }
                }
            }

        }
    }
    if (showFullImage && bitmap != null) {
        Dialog(
            onDismissRequest = { showFullImage = false}
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .clickable { showFullImage = false },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Full invoice image",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

fun saveImageToInternalStorage(
    context: Context,
    uri: Uri,
    billId: Long
): String {
    val invoiceDir = File(context.filesDir, "invoices")
    if (!invoiceDir.exists()) {
        invoiceDir.mkdirs()
    }

    val file = File(
        invoiceDir,
        "bill_${billId}_${System.currentTimeMillis()}.jpg"
    )

    context.contentResolver.openInputStream(uri).use { input ->
        FileOutputStream(file).use { output ->
            input?.copyTo(output)
        }
    }
    return file.absolutePath
}

@Composable
fun TenantSlider(
    tenantName: String,
    percentage: Float,
    amountText: String,
    isPaid: Boolean,
    onAmountChange: (String) -> Unit,
    onTenantPaidChange: (Boolean) -> Unit,
    onPercentageChange: (Float) -> Unit,
    onAddDueDateClick: () -> Unit,
    onRemove: () -> Unit,
    readOnly: Boolean,
    dueDateMillis: Long?,
    paidDateMillis: Long?,
    modifier: Modifier = Modifier
) {
    val dueDateLabel = dueDateMillis?.let {
        "Due: ${convertMillisToDate(it)}"
    } ?: "Add due date"

    val paidDateLabel = if (isPaid && paidDateMillis != null) {
        "Paid: ${convertMillisToDate(paidDateMillis)}"
    } else null

    Card(
        modifier = Modifier
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPaid) MaterialTheme.colorScheme.secondaryContainer else { MaterialTheme.colorScheme.surfaceVariant}
        )
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding( 8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    //Remove tenant slider when editing
                    if (!readOnly) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove tenant",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .clickable { onRemove() }
                                .padding(end = 4.dp)
                        )
                    }
                    Text(
                        text = tenantName,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // adjusted amount from tenant slider percentage
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { newText ->
                        onAmountChange(newText)
                    },
                    enabled = !readOnly,
                    readOnly = readOnly,
                    label = { Text("Amount (£)") },
                    modifier = Modifier.width(110.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // tenant slider, 99 steps to keep the range whole numbers
                Slider(
                    value = percentage,
                    onValueChange = onPercentageChange,
                    valueRange = 0f..100f,
                    steps = 99,
                    enabled = !readOnly,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${percentage.roundToInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ){
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 4.dp)
                ) {
                    // Tenant bill due date button
                    Text(
                        text = dueDateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .let { base ->
                                if (readOnly) base else base.clickable { onAddDueDateClick() }
                            },
                    )

                    if (paidDateLabel != null) {
                        Text(
                            text = paidDateLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }


                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ){
                    Text(
                        "Tenant Paid",
                        style = MaterialTheme.typography.labelMedium,
                        color =  MaterialTheme.colorScheme.primary
                    )
                    Checkbox(
                        checked = isPaid,
                        onCheckedChange = { checked ->
                            onTenantPaidChange(checked)
                        },
                        modifier = Modifier,
                        enabled = true,
                        colors = CheckboxDefaults.colors()
                    )
                }

            }
        }
    }
}


@Composable
fun TenantSlidersSection(
    billWithTenants: UtilityBillWithTenantsBills,
    propertyTenants: List<Tenant>,
    isEditing: Boolean,
    billAmount: Double,
    onSharesChanged: (amounts: Map<Long, Double>, dueDatesMillis: Map<Long, Long?>) -> Unit,
    onTenantPaidChange: (tenantId: Long, isPaid: Boolean) -> Unit
) {
    val bill = billWithTenants.bill
    val tenantBills = billWithTenants.tenantBills
    val billId = bill.id
    var tenantIdForDatePicker by remember { mutableStateOf<Long?>(null)}
    var dueDates by remember(billId) {
        mutableStateOf(
            tenantBills.associate { tb ->
                tb.tenantId to tb.dueDate?.toEpochMilli()
            }
        )
    }
    var paidStates by remember(billId) {
        mutableStateOf(
            tenantBills.associate { tb ->
                tb.tenantId to tb.isPaid
            }
        )
    }
    var paidDates by remember(billId) {
        mutableStateOf(
            tenantBills.associate { tb ->
                tb.tenantId to tb.datePaid?.toEpochMilli()
            }
        )
    }
    val hasExistingShares = tenantBills.isNotEmpty()
    val readOnly = hasExistingShares && !isEditing
    var selectedTenantId by remember(billId) {
        mutableStateOf(
            tenantBills.map { it.tenantId }
        )
    }
    var percentages by remember(billId) {
        mutableStateOf(
            if (tenantBills.isEmpty()) {
                emptyMap()
            } else {
                val totalTenantAmount = tenantBills.sumOf { it.amount }
                if (totalTenantAmount <= 0.0){
                    val equal = tenantBills.associate { tb ->
                        tb.tenantId to (100f/tenantBills.size)
                    }
                    normaliseTo100(equal)
                } else {
                    val raw = tenantBills.associate {tb ->
                        val pct = (tb.amount / totalTenantAmount) * 100.0
                        tb.tenantId to pct.toFloat()
                    }
                    normaliseTo100(raw)
                }
            }
        )
    }
    var isMenuOpen by remember {mutableStateOf(false)}

    val remainingTenants = propertyTenants.filter { it.id !in selectedTenantId.toSet()}
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Tenant shares",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {

            //If no tenants are selected
            if (selectedTenantId.isEmpty()) {
                Text(
                    text = "No tenants added yet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            } else if (remainingTenants.isEmpty()) {
                Text(
                    text = "All tenants added",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            // if editing and there are still tenants that can be added to the utility bill
            if (isEditing && remainingTenants.isNotEmpty()) {
                //Fill all tenants button
//                Box {
//                    Button(
//                        onClick = {
//                            val allTenantIds = tenants.map { it.id }
//                            selectedTenantId = allTenantIds
//
//                            val equalShare =
//                                allTenantIds.associateWith { 100f/ allTenantIds.size }
//                            percentages = normaliseTo100(equalShare)
//                        }
//                    ) {
//                        Text("Fill tenants")
//                    }
//                }
//                Spacer(modifier = Modifier.weight(1f))
                Box {
                    Button(onClick = { isMenuOpen = true }) {
                        Text("Add tenant")
                    }

                    // drop down showing tenants associated with utility bills property
                    DropdownMenu(
                        expanded = isMenuOpen,
                        onDismissRequest = { isMenuOpen = false }
                    ) {
                        remainingTenants.forEach { tenant ->
                            DropdownMenuItem(
                                text = { Text(tenant.name)},
                                onClick = {
                                    selectedTenantId = selectedTenantId + tenant.id

                                    val equalShare = selectedTenantId.associateWith {
                                        100f/selectedTenantId.size
                                    }
                                    percentages = normaliseTo100(equalShare)
                                    isMenuOpen = false
                                }
                            )
                        }
                    }
                }
            }
        }
        val sharesCents = remember(billAmount, selectedTenantId, percentages) {
            computeSharesCents(billAmount, selectedTenantId, percentages)
        }
        val currentAmounts = remember(sharesCents, selectedTenantId) {
            sharesCents
                .filterKeys { it in selectedTenantId.toSet()}
                .mapValues { (_, cents) -> cents / 100.0 }
        }

        LaunchedEffect(currentAmounts, dueDates) {
            onSharesChanged(currentAmounts, dueDates)
        }

        selectedTenantId.forEach { tenantId ->
            val tenant = propertyTenants.firstOrNull { it.id == tenantId} ?: return@forEach
            val pct = percentages[tenantId] ?: 0f
            val dueDateForTenant = dueDates[tenantId]
            val isPaid = paidStates[tenantId] ?: false
            val paidDateForTenant = paidDates[tenantId]

            val cents = sharesCents[tenantId] ?: 0
            val amountText = String.format("%.2f", cents /100.0)

            TenantSlider(
                tenantName = tenant.name,
                percentage = pct,
                amountText = amountText,
                isPaid = isPaid,
                onAmountChange = { newText ->
                    if (!readOnly) {
                        val cleaned = newText
                            .replace("£", "")
                            .replace(",", "")
                            .trim()
                        val newAmount = cleaned.toDoubleOrNull()
                        if (newAmount != null && billAmount > 0.0) {
                            val newPct = ((newAmount/billAmount)*100.0)
                                .toFloat()
                                .coerceIn(0f, 100f)

                            percentages = onPercentageChanged(
                                current = percentages,
                                changedId = tenantId,
                                newValue = newPct
                            )
                        }
                    }
                },
                onPercentageChange = { newValue ->
                    if (!readOnly) {
                        percentages = onPercentageChanged(
                            current = percentages,
                            changedId = tenantId,
                            newValue = newValue
                        )
                    }
                },
                onTenantPaidChange = { checked ->
                    paidStates = paidStates + (tenantId to checked)
                    val nowMillis = if (checked) System.currentTimeMillis() else null
                    paidDates = paidDates + (tenantId to nowMillis)
                    onTenantPaidChange(tenantId, checked)
                },
                onAddDueDateClick = {
                    if (!readOnly) {
                        tenantIdForDatePicker = tenantId
                    }
                },
                onRemove = {
                    if (!readOnly) {
                        val newIds = selectedTenantId.filterNot { it == tenantId }
                        selectedTenantId = newIds
                        percentages = onTenantRemoved(percentages, newIds)
                        dueDates = dueDates - tenantId
                    }
                },
                readOnly = readOnly,
                dueDateMillis = dueDateForTenant,
                paidDateMillis = paidDateForTenant
            )
        }
        if (tenantIdForDatePicker != null) {
            DatePickerModal(
                onDateSelected = {millis ->
                    val id = tenantIdForDatePicker!!
                    dueDates = dueDates + (id to millis)
                },
                onDismiss = { tenantIdForDatePicker = null}
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerModal(
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberDatePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = state.selectedDateMillis
                    if (millis != null) {
                        onDateSelected(millis)
                    }
                    onDismiss()
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(
            state = state,
            showModeToggle = false
        )
    }
}

fun convertMillisToDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
    return formatter.format(Date(millis))
}

fun atNineAm(millisAtMidnight: Long): Long{
    val calendar = java.util.Calendar.getInstance().apply {
        timeInMillis = millisAtMidnight
        set(java.util.Calendar.HOUR_OF_DAY, 9)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND,0)
    }
    return calendar.timeInMillis
}

@Composable
fun SupplierDropdown(
    suppliers: List<UtilitySupplier>,
    selectedSupplierId: Long?,
    isEditing: Boolean,
    onSupplierSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedName = suppliers
        .firstOrNull { it.id == selectedSupplierId }
        ?.name ?: ""

    Box(modifier = modifier) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            enabled = isEditing,
            label = { Text("Supplier") },
            modifier = Modifier
                .fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(enabled = isEditing){
                    expanded = true
                }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            suppliers.forEach { supplier ->
                DropdownMenuItem(
                    text = { Text(supplier.name) },
                    onClick = {
                        onSupplierSelected(supplier.id)
                        expanded = false
                    }
                )
            }
        }
    }
}



private fun computeSharesCents(
    billAmount: Double,
    selectedTenantIds: List<Long>,
    percentages: Map<Long, Float>
): Map<Long, Int> {
    if (billAmount <= 0.0 || selectedTenantIds.isEmpty()) return emptyMap()

    val totalCents = (billAmount * 100).roundToInt()

    val baseSharesCents: MutableMap<Long, Int> = selectedTenantIds.associateWith { id ->
        val pct = percentages[id] ?: 0f
        val exactCents = billAmount * (pct / 100f) * 100.0
        exactCents.toInt()
    }.toMutableMap()

    val baseTotal = baseSharesCents.values.sum()
    var remaining = totalCents - baseTotal

    if (remaining != 0) {
        val sortedIds = selectedTenantIds.sortedByDescending { id ->
            val pct = percentages[id] ?: 0f
            val exactCents = billAmount * (pct / 100f) * 100.0
            exactCents - floor(exactCents)
        }

        val delta = if (remaining > 0) 1 else -1
        for (id in sortedIds) {
            if (remaining == 0) break
            baseSharesCents[id] = baseSharesCents[id]!! + delta
            remaining -= delta
        }
    }

    return baseSharesCents
}

private fun onTenantRemoved(
    current: Map<Long, Float>,
    remainingIds: List<Long>
): Map<Long, Float> {
    if (remainingIds.isEmpty()) return emptyMap()
    if (remainingIds.size == 1) return mapOf(remainingIds.first() to 100f)

    val filtered = current.filterKeys { it in remainingIds.toSet() }
    return normaliseTo100(filtered)
}

private fun onPercentageChanged(
    current: Map<Long, Float>,
    changedId: Long,
    newValue: Float
): Map<Long, Float> {
    if (current.isEmpty()) return emptyMap()

    val clampedNew = newValue.coerceIn(0f, 100f)

    if(current.size == 1){
        return mapOf(changedId to 100f)
    }

    val others = current.filterKeys { it != changedId }
    val othersTotal = others.values.sum()

    val remaining = 100f - clampedNew

    val newOthers =
        if (othersTotal <= 0f) {
            val per = if (others.isNotEmpty()) remaining / others.size else 0f
            others.mapValues { per }
        } else {
            val factor = remaining / othersTotal
            others.mapValues {(_, v) -> (v * factor).coerceAtLeast(0f)}
        }
    return buildMap {
        put(changedId, clampedNew)
        putAll(newOthers)
    }
}

private fun normaliseTo100(values: Map<Long, Float>): Map<Long, Float> {
    if (values.isEmpty()) return emptyMap()
    val total = values.values.sum()

    if (abs(total - 100f) <0.01f){
        return values
    }

    val scaled = values.mapValues { (_,v) ->
        if(total == 0f) 0f else v * (100f / total)
    }

    val result = scaled.toMutableMap()
    val newTotal = result.values.sum()
    val diff = 100f - newTotal

    val maxKey = result.maxByOrNull { it.value }?.key
    if (maxKey != null){
        result[maxKey] = result[maxKey]!! + diff
    }
    return result
}