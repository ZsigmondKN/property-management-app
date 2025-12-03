package com.example.team07application.utilitybills

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.team07application.relational.bill.UtilityBillWithTenantsBills
import com.example.team07application.tenant.data.Tenant
import kotlin.math.roundToInt

@Composable
fun IndividualUtilityBillScreen(
    innerPadding: PaddingValues,
    billWithTenants: UtilityBillWithTenantsBills,
    propertyTenants: List<Tenant>,
    onSaveTenantAmounts: (UtilityBillWithTenantsBills, Map<Long, Double>) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        verticalArrangement = Arrangement.Top
    ) {
        item {
            UtilityBillInfo(billWithTenants,
                isEditing = isEditing)
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { isEditing = !isEditing }
                ) {
                    Icon(
                        imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                        contentDescription = if (isEditing) "Finish editing" else "Edit"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isEditing) "Done" else "Edit")
                }
            }
        }
        item {
            TenantSlidersSection(
                billWithTenants,
                propertyTenants = propertyTenants,
                isEditing = isEditing,
                onSaveClick = { amountsPerTenant ->
                    onSaveTenantAmounts(billWithTenants, amountsPerTenant)
                }
            )
        }
    }
}

@Composable
fun UtilityBillInfo(
    billWithTenants: UtilityBillWithTenantsBills,
    isEditing: Boolean
) {
    val bill = billWithTenants.bill
    val supplier = billWithTenants.utilitySupplier

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Bill Amount & Supplier
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = "£${"%,.2f".format(bill.amount)}",
                onValueChange = {},
                enabled = isEditing,
                readOnly = !isEditing,
                label = { Text("Amount" ) },
                modifier = Modifier
                    .weight(1f)
            )
            Spacer(modifier = Modifier.width(16.dp))
            OutlinedTextField(
                value = supplier.name,
                onValueChange = {},
                enabled = isEditing,
                readOnly = !isEditing,
                label = { Text("Supplier" ) },
                modifier = Modifier
                    .weight(1f)
            )

        }
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ){
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = "Add reminder date"
            )

            Text(
                text = "Optional",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.width(16.dp))
            RequestContentPermission()
        }
    }
}

@Composable
fun RequestContentPermission() {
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
    }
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
                    modifier = Modifier.size(400.dp)
                )
            }
        }
    }
}

@Composable
fun TenantSlider(
    tenantName: String,
    billWithTenants: UtilityBillWithTenantsBills,
    percentage: Float,
    onPercentageChange: (Float) -> Unit,
    onAddDueDateClick: () -> Unit,
    onRemove: () -> Unit,
    readOnly: Boolean,
    modifier: Modifier = Modifier
) {
    val bill = billWithTenants.bill
    Card(
        modifier = Modifier
            .padding(vertical = 8.dp)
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

                OutlinedTextField(
                    value = "£${"%,.2f".format(bill.amount * (percentage / 100))}",
                    onValueChange = {},
                    enabled = false,
                    readOnly = true,
                    label = { Text("Amount") },
                    modifier = Modifier.width(110.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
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

            Text(
                text = "Add due date",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .let { base ->
                        if (readOnly) base else base.clickable { onAddDueDateClick }
                    },


                )
        }
    }
}


@Composable
fun TenantSlidersSection(
    billWithTenants: UtilityBillWithTenantsBills,
    propertyTenants: List<Tenant>,
    isEditing: Boolean,
    onSaveClick: (Map<Long, Double>) -> Unit
) {
    val bill = billWithTenants.bill
    val tenants = propertyTenants
    val tenantBills = billWithTenants.tenantBills
    val billId = bill.id

    val hasExistingShares = tenantBills.isNotEmpty()
    val readOnly = hasExistingShares && !isEditing

    var selectedTenantId by remember(billId) {
        mutableStateOf(
            tenantBills.map { it.tenantId }
        )
    }
    var percentages by remember(billId) {
        mutableStateOf(
            if (tenantBills.isEmpty() || bill.amount == 0.0) {
                emptyMap()
            } else {
                val raw = tenantBills.associate {tb ->
                    val pct = (tb.amount / bill.amount) * 100.0
                    tb.tenantId to pct.toFloat()
                }
                normaliseTo100(raw)
            }
        )
    }
    var isMenuOpen by remember {mutableStateOf(false)}

    val remainingTenants = tenants.filter { it.id !in selectedTenantId.toSet()}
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
            horizontalArrangement = Arrangement.SpaceBetween) {
            if (selectedTenantId.isEmpty()) {
                Text(
                    text = "No tenants added yet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (!readOnly && remainingTenants.isNotEmpty()) {
                Box {
                    Button(
                        onClick = {
                            val allTenantIds = tenants.map { it.id }
                            selectedTenantId = allTenantIds

                            val equalShare =
                                allTenantIds.associateWith { 100f/ allTenantIds.size }
                            percentages = normaliseTo100(equalShare)
                        }
                    ) {
                        Text("Fill tenants")
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Box {
                    Button(onClick = { isMenuOpen = true }) {
                        Text("Add tenant")
                    }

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
            } else if (!hasExistingShares && selectedTenantId.isNotEmpty()) {
                Text(
                    text = "All tenants added",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        selectedTenantId.forEach { tenantId ->
            val tenant = tenants.firstOrNull { it.id == tenantId} ?: return@forEach
            val pct = percentages[tenantId] ?: 0f

            TenantSlider(
                tenantName = tenant.name,
                percentage = pct,
                onPercentageChange = { newValue ->
                    if (!readOnly) {
                        percentages = onPercentageChanged(
                            current = percentages,
                            changedId = tenantId,
                            newValue = newValue
                        )
                    }
                },
                onAddDueDateClick = {/*TODO later*/},
                billWithTenants = billWithTenants,
                onRemove = {
                    if (!readOnly) {
                        val newIds = selectedTenantId.filterNot { it == tenantId }
                        selectedTenantId = newIds
                        percentages = onTenantRemoved(percentages, newIds)
                    }
                },
                readOnly = readOnly
            )
        }
        if (!readOnly) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {

                Button(
                    enabled = selectedTenantId.isNotEmpty(),
                    onClick = {
                        val billAmount = billWithTenants.bill.amount
                        val amounts: Map<Long, Double> =
                            percentages
                                .filterKeys { it in selectedTenantId.toSet() }
                                .mapValues { (_, pct) ->
                                    val share = billAmount * (pct / 100f)
                                    String.format("%.2f", share).toDouble()
                                }
                        onSaveClick(amounts)
                    }
                ) {
                    Text("Save shares")
                }
            }
        }
    }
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

    if (kotlin.math.abs(total - 100f)<0.01f){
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