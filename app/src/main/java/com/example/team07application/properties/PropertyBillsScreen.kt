package com.example.team07application.properties

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WindPower
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.team07application.AppDatabase
import com.example.team07application.bills.data.Bill
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType


@Composable
fun PropertyBillsScreen(
    propertyId: Long,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var bills by remember { mutableStateOf<List<Bill>>(emptyList()) }
    var tenants by remember { mutableStateOf<List<String>>(emptyList()) }
    var showAddDialog by remember { mutableStateOf(false)}
    val scope = rememberCoroutineScope()

    LaunchedEffect(propertyId) {
        val db = AppDatabase.getDatabase(context)
        val allBills = db.billDao().getAllBills()
        bills = allBills
            .filter { it.propertyId == propertyId }

        val propertyWithTenants = db.propertyDao().getPropertyWithTenants(propertyId)
        tenants = propertyWithTenants?.tenants
            ?.map { it.name }
            ?: emptyList()
    }

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            NewBill { showAddDialog = true }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { innerPadding ->
        if (bills.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No bills found")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)

            ) {
                items(bills.sortedByDescending { it.dueDate }) { bill ->
                    BillCard(
                        bill = bill,
                        icon = when (bill.utilityType.lowercase()) {
                            "electric", "electricity" -> Icons.Default.ElectricBolt
                            "gas" -> Icons.Default.WindPower
                            "water" -> Icons.Default.WaterDrop
                            "internet" -> Icons.Default.Wifi
                            else -> Icons.Default.WindPower
                        },
                        statusLabel = "Upcoming",
                        onClick = {}
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddBillDialog(
            tenants = tenants,
            onDismiss = { showAddDialog = false },
            onSave = { amount, utilityType, supplier, dueDate, shares ->
                scope.launch {
                    val db = AppDatabase.getDatabase(context)

                    val newBill = Bill(
                        id = 0,
                        propertyId = propertyId,
                        amount = amount,
                        utilityType = utilityType,
                        utilitySupplier = supplier,
                        issueDate = Instant.now(),
                        dueDate = dueDate
                    )

                    db.billDao().insert(newBill)

                    val allBills = db.billDao().getAllBills()
                    bills = allBills.filter { it.propertyId == propertyId }

                    showAddDialog = false
                }
            }
        )
    }


}

@Composable
fun BillCard(
    bill: Bill,
    icon: ImageVector,
    statusLabel: String,
    onClick: () -> Unit
) {
    val cardColour = Color.White

    Surface(
        modifier = Modifier
            .fillMaxWidth(),
        color = cardColour,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                )

            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${bill.utilityType} Bill",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Amount £${String.format("%.2f", bill.amount)}",
                    fontSize = 13.sp
                )
                Text(
                    text = "Due: ${formatInstant(bill.dueDate)}",
                    fontSize = 13.sp
                )
            }

        }
    }
}

@Composable
fun NewBill(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
    ) {
        Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBillDialog(
    tenants: List<String>,
    onDismiss: () -> Unit,
    onSave: (amount: Double, utilityType: String, supplier: String, dueDate: Instant, shares: Map<String, Int>) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var supplier by remember { mutableStateOf("") }

    var utilityType by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    var sliderValues = remember(tenants) {
        val initial = if (tenants.isNotEmpty()) 100f / tenants.size else 0f
        tenants.associateWith { mutableStateOf(initial) }
    }

    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedDateLabel = datePickerState.selectedDateMillis?.let { millis ->
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        formatter.format(Date(millis))
    } ?: "Date"


    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .widthIn(max = 300.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "New Bill",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                // Amount & Due Date
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Amount") },
                        modifier = Modifier
                            .weight(1f)
                            .height(72.dp),
                        singleLine = true
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                        ) {


                            OutlinedTextField(
                                value = selectedDateLabel,
                                onValueChange = {},
                                label = { Text("Due Date") },
                                readOnly = true,
                                singleLine = true,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = "Date"
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .padding(end = 8.dp)
                                    .clickable { showDatePicker = true}
                            )
                        }
                    }
                }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded}
                ) {
                    OutlinedTextField(
                        value = utilityType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Utility Type")},
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier
                            .menuAnchor(type = MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .height(72.dp),
                        singleLine = true
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        listOf("Electricity", "Gas", "Water", "Internet", "Other").forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type)},
                                onClick = {
                                    utilityType = type
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                // Supplier
                OutlinedTextField(
                    value = supplier,
                    onValueChange = { supplier = it },
                    label = { Text("Supplier") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Attach invoice image")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.Image, contentDescription = "Pick image")
                        }
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = "Take photo")
                        }
                    }

                }

                // tenant sliders
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tenants.forEach { name ->
                        val valueState = sliderValues[name]!!
                        val percent = valueState.value.toInt()

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = name,
                                modifier = Modifier.weight(0.9f)
                            )

                            Slider(
                                value = valueState.value,
                                onValueChange = { newValue ->
                                    valueState.value = newValue
                                    normaliseShares(sliderValues, activeKey = name)
                                },
                                valueRange = 0f..100f,
                                modifier = Modifier.weight(1.5f)
                            )

                            Text(
                                text = "$percent %",
                                modifier = Modifier.weight(0.6f),
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // buttons
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = {
                        val amount = amountText.toDoubleOrNull()
                        val millis = datePickerState.selectedDateMillis
                        if (amount != null && supplier.isNotBlank() && utilityType.isNotBlank() && millis != null) {
                            val dueDate = Instant.ofEpochMilli(millis)
                            val shares = sliderValues.mapValues { (_, state) ->
                                state.value.toInt()
                            }
                            onSave(amount, utilityType, supplier, dueDate, shares)
                        }
                    }) {
                        Text("Save")
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false
            )
        }
    }
}

private fun normaliseShares(
    sliderValues: Map<String, MutableState<Float>>,
    activeKey: String
) {
    val activeState = sliderValues[activeKey] ?: return
    val active = activeState.value.coerceIn(0f, 100f)
    activeState.value = active

    val others = sliderValues.filterKeys { it != activeKey }
    val otherTotal = others.values.sumOf { it.value.toDouble() }.toFloat()
    val remaining = 100f - active

    when {
        remaining <= 0f -> {
            activeState.value = 100f
            others.values.forEach { it.value = 0f }
        }

        otherTotal == 0f -> {

        }

        else -> {
            val factor = remaining / otherTotal
            others.values.forEach { state ->
                state.value = (state.value * factor).coerceIn(0f, 100f)
            }
        }
    }
}

private val displayDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd/MM/yyyy")
        .withZone(ZoneId.systemDefault())

fun formatInstant(instant: Instant): String {
    return displayDateFormatter.format(instant)
}
