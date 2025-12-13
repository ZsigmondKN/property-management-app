package com.example.team07application.utilitybills

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.team07application.LocalNavigator
import com.example.team07application.relational.bill.UtilityBillWithTenantsBills
import com.example.team07application.utilitybills.utilitybill.IndividualUtilityBillScreen
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import com.example.team07application.utilitybills.add.AddUtilityBillScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtilityBillsListScreen(
    innerPadding: PaddingValues,
    viewModel: BillsViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.loadBills()
    }

    val billsState = viewModel.billsState
    val searchQuery = viewModel.searchQuery
    val currentFilter = viewModel.currentFilter
    val currentSort = viewModel.currentSort
    val navigator = LocalNavigator.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        BillsListSection(
            bills = billsState.filteredBills,
            searchQuery = searchQuery,
            onSearchChange = { viewModel.onSearch(it) },
            currentFilter = currentFilter,
            onFilterChange = { viewModel.onFilter(it) },
            currentSort = currentSort,
            onSortChange = { viewModel.onSort(it) },
            onBillClick = { billWithTenants ->
                navigator.to(
                    billWithTenants.utilitySupplier.name + " Bill",
                    content = {padding ->
                        IndividualUtilityBillScreen(
                            billWithTenants = billWithTenants,
                            innerPadding = padding
                        )
                    }
                )
            }
        )
        Button(
            onClick = {
                navigator.to(
                    "Add Utility Bill",
                    content = { padding ->
                        AddUtilityBillScreen(
                            innerPadding = padding,
                            prefilledPropertyId = null,
                            onSaved = { viewModel.loadBills() }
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
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add") }

    }
}


@Composable
fun BillsListSection(
    bills: List<UtilityBillWithTenantsBills>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    currentFilter: BillFilter,
    onFilterChange: (BillFilter) -> Unit,
    currentSort: BillSort,
    onSortChange: (BillSort) -> Unit,
    onBillClick: (UtilityBillWithTenantsBills) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        // search bar and sorting
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search supplier...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search icon") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box {
                var expanded by remember { mutableStateOf(false) }
                OutlinedButton(
                    onClick = { expanded = true },
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Sort by:", style = MaterialTheme.typography.labelSmall)
                        Text(currentSort.name.capitalise())
                    }
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Sort arrow",
                        modifier = Modifier.padding(start = 2.dp)
                    )
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    BillSort.entries.forEach { sortType ->
                        DropdownMenuItem(
                            text = { Text(sortType.name.capitalise()) },
                            onClick = { onSortChange(sortType); expanded = false }
                        )
                    }
                }
            }
        }

        // filter tabs
        TabRow(
            selectedTabIndex = currentFilter.ordinal,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[currentFilter.ordinal]),
                    color = MaterialTheme.colorScheme.primary
                )
            },
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            BillFilter.entries.forEach { filter ->
                Tab(
                    selected = currentFilter == filter,
                    onClick = { onFilterChange(filter) },
                    text = { Text(filter.name.capitalise()) }
                )
            }
        }

        // bills list
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
                if (bills.isEmpty()) {
                    item {
                        Text(text = "No utility bills found", modifier = Modifier.padding(16.dp))
                    }
                } else {
                items(bills) { bill ->
                    BillCard(bill, onClick = {onBillClick(bill)})
                }
            }
        }


    }
}

@Composable
fun BillCard(
    billWithTenants: UtilityBillWithTenantsBills,
    onClick: () -> Unit
) {
    val bill = billWithTenants.bill
    val supplier = billWithTenants.utilitySupplier
    val isPaid = billWithTenants.isPaid
    val icon = when {
        supplier.utilityType.contains("Electric", true) -> Icons.Default.WbSunny
        supplier.utilityType.contains("Gas", true) -> Icons.Default.LocalFireDepartment
        supplier.utilityType.contains("Water", true) -> Icons.Default.WaterDrop
        supplier.utilityType.contains("Internet", true) -> Icons.Default.Wifi
        else -> Icons.Default.Receipt
    }

    val formatter = remember {
        DateTimeFormatter.ofPattern("dd MMMM yyyy").withZone(ZoneId.systemDefault())
    }

    val calculations = remember(billWithTenants) {
        val today = java.time.LocalDate.now()
        val zoneId = ZoneId.systemDefault()
        val isLateCalc = !billWithTenants.isPaid && billWithTenants.tenantBills.any {
            !it.isPaid && it.dueDate != null && it.dueDate.atZone(zoneId).toLocalDate().isBefore(today)
        }

        val dateCalc = billWithTenants.tenantBills.mapNotNull { it.dueDate }.minOrNull() ?: bill.issueDate

        Pair(isLateCalc, dateCalc)
    }

    val isLate = calculations.first
    val displayDate = calculations.second


    val (statusText, containerColor, contentColor) = when {
        isPaid -> Triple(
            "Paid",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer
        )
        isLate -> Triple(
            "Late",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer
        )
        else -> Triple(
            "Due",
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer
        )
    }

    // bills card
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = icon,
                        tint = MaterialTheme.colorScheme.onSurface,
                        contentDescription = "Bill type icon",
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column (modifier = Modifier.weight(1f)) {
                Text(
                    text = supplier.name,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "Issued: ${formatter.format(bill.issueDate)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                if (displayDate != null) {
                    Text(
                        text = "Due: ${formatter.format(displayDate)}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "£${"%,.2f".format(bill.amount)}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                StatusChip(
                    text = statusText,
                    containerColor = containerColor,
                    contentColor = contentColor
                )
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

@Composable
fun StatusChip(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = text,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

fun String.capitalise(): String {
    return this.replace("_", " ").lowercase().split(" ").joinToString(" ") { word ->
        word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.UK) else it.toString() }
    }
}