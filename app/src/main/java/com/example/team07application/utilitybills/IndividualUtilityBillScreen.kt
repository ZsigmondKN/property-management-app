package com.example.team07application.utilitybills

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.team07application.relational.bill.UtilityBillWithTenantsBills
import kotlin.math.roundToInt

@Composable
fun IndividualUtilityBillScreen(
    innerPadding: PaddingValues,
    billWithTenants: UtilityBillWithTenantsBills
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ){
        UtilityBillInfo(billWithTenants)
        TenantSlidersSection(billWithTenants)

    }
}

@Composable
fun UtilityBillInfo(
    billWithTenants: UtilityBillWithTenantsBills
) {
    val bill = billWithTenants.bill
    val supplier = billWithTenants.utilitySupplier

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row() {
            Column {
                OutlinedTextField(
                    value = "£${"%,.2f".format(bill.amount)}",
                    onValueChange = {},
                    enabled = true,
                    readOnly = true,
                    label = { Text("Amount" ) }
                )
                OutlinedTextField(
                    value = supplier.name,
                    onValueChange = {},
                    enabled = true,
                    readOnly = true,
                    label = { Text("Supplier" ) }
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
    modifier: Modifier = Modifier
) {
    var bill = billWithTenants.bill
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ){
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove tenant",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .clickable{ onRemove() }
                        .padding(end = 4.dp)
                )
                Text(
                    text = tenantName,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            OutlinedTextField(
                value = "£${"%,.2f".format(bill.amount*(percentage/100))}",
                onValueChange = {},
                enabled = true,
                readOnly = false,
                label = { Text("Amount" ) },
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
                .clickable { onAddDueDateClick() },


        )
    }
}


@Composable
fun TenantSlidersSection(
    billWithTenants: UtilityBillWithTenantsBills
) {
    val tenants = billWithTenants.tenants

    var selectedTenantId by remember(tenants) {mutableStateOf<List<Long>>(emptyList())}
    var percentages by remember(tenants) { mutableStateOf<Map<Long, Float>>(emptyMap()) }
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

            if (remainingTenants.isNotEmpty()) {
                Box(

                ) {
                    Button(
                        onClick = { isMenuOpen = true }
                    ) {
                        Text("Add tenant")
                    }

                    DropdownMenu(
                        expanded = isMenuOpen,
                        onDismissRequest = { isMenuOpen = false }
                    ) {
                        remainingTenants.forEach { tenant ->
                            DropdownMenuItem(
                                text = { Text(tenant.name) },
                                onClick = {
                                    selectedTenantId = selectedTenantId + tenant.id

                                    // Split the share equally when new tenant is added.
                                    val equalShare = selectedTenantId.associateWith { 100f/selectedTenantId.size }
                                    percentages = normaliseTo100(equalShare)

                                    isMenuOpen = false
                                }
                            )
                        }
                    }
                }
            } else if (selectedTenantId.isNotEmpty()){
                Text(
                    text = "All tenants added",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        selectedTenantId.forEach { tenantId ->
            val tenant = tenants.first {it.id == tenantId}
            val pct = percentages[tenantId] ?: 0f

            TenantSlider(
                tenantName = tenant.name,
                percentage = pct,
                onPercentageChange = { newValue ->
                    percentages = onPercentageChanged(
                        current = percentages,
                        changedId = tenantId,
                        newValue = newValue
                    )
                },
                onAddDueDateClick = {},
                billWithTenants = billWithTenants,
                onRemove = {
                    val newIds = selectedTenantId.filterNot { it == tenantId }
                    selectedTenantId = newIds
                    percentages = onTenantRemoved(percentages, newIds)
                }
            )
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

private fun normaliseTo100(map: Map<Long, Float>): Map<Long, Float> {
    if (map.isEmpty()) return emptyMap()

    val total = map.values.sum()
    if (total <= 0f) {
        val per = 100f / map.size
        return map.mapValues { per }
    }
    val factor = 100f / total
    val normalised = map.mapValues { (_, v) -> v * factor }

    val sum = normalised.values.sum()
    if(sum != 100f) {
        val maxEntry = normalised.maxByOrNull { it.value }?.key
        if (maxEntry != null) {
            return normalised.toMutableMap().apply {
                this[maxEntry] = this[maxEntry]!! + (100f - sum)
            }
        }
    }
    return normalised
}