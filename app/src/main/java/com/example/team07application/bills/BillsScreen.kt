package com.example.team07application.bills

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
import com.example.team07application.relational.bill.BillWithTenants
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillsScreen(
    innerPadding: PaddingValues,
    viewModel: BillsViewModel = viewModel()
) {
    val billsState = viewModel.billsState
    val searchQuery = viewModel.searchQuery
    val currentFilter = viewModel.currentFilter
    val currentSort = viewModel.currentSort

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        val sheetHeightAmount = 0.45f
        val dynamicPeekHeight = maxHeight * sheetHeightAmount

        BottomSheetScaffold(
            modifier = Modifier.fillMaxSize(),
            sheetPeekHeight = dynamicPeekHeight,
            sheetContainerColor = MaterialTheme.colorScheme.surface,
            sheetContent = {
                BillsListSection(
                    bills = billsState.filteredBills,
                    searchQuery = searchQuery,
                    onSearchChange = { viewModel.onSearch(it) },
                    currentFilter = currentFilter,
                    onFilterChange = { viewModel.onFilter(it) },
                    currentSort = currentSort,
                    onSortChange = { viewModel.onSort(it) }
                )
            }
        ) { scaffoldPadding ->
            BillsOverviewSection(
                billsState = billsState,
                modifier = Modifier.padding(scaffoldPadding)
            )
        }
    }
}

@Composable
fun BillsOverviewSection(billsState: BillsState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OverviewCard(
                title = "Total Expenses",
                amount = "£${"%,.2f".format(billsState.totalExpenses)}",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            OverviewCard(
                title = "Total Paid",
                amount = "£${"%,.2f".format(billsState.totalPaid)}",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OverviewCard(
                title = "Outstanding",
                amount = "£${"%,.2f".format(billsState.outstanding)}",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            OverviewCard(
                title = "Next Due",
                amount = "£${"%,.2f".format(billsState.nextDueAmount)}",
                subtitle = billsState.nextDueDays?.let { "$it day(s)" } ?: "No bills due",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}

@Composable
fun BillsListSection(
    bills: List<BillWithTenants>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    currentFilter: BillFilter,
    onFilterChange: (BillFilter) -> Unit,
    currentSort: BillSort,
    onSortChange: (BillSort) -> Unit
) {
    Column(modifier = Modifier.fillMaxHeight().fillMaxWidth().padding(16.dp)) {

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search bills...") },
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
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            BillFilter.entries.forEach { filter ->
                Tab(
                    selected = currentFilter == filter,
                    onClick = { onFilterChange(filter) },
                    text = { Text(filter.name.capitalise()) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth()
        ) {
            items(bills) { bill ->
                BillCard(bill)
            }
        }
    }
}

@Composable
fun OverviewCard(title: String, amount: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimary)
            Text(text = amount, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            if (subtitle != null) {
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun BillCard(billWithTenants: BillWithTenants) {
    val bill = billWithTenants.bill
    val isPaid = billWithTenants.isPaid
    val isLate = !isPaid && bill.dueDate.isBefore(java.time.Instant.now())

    val icon = when {
        bill.utilityType.contains("Electric", true) -> Icons.Default.WbSunny
        bill.utilityType.contains("Gas", true) -> Icons.Default.LocalFireDepartment
        bill.utilityType.contains("Water", true) -> Icons.Default.WaterDrop
        bill.utilityType.contains("Internet", true) -> Icons.Default.Wifi
        else -> Icons.Default.Receipt
    }

    val formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy")
        .withZone(ZoneId.systemDefault())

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

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "Bill type icon",
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${bill.utilityType} Bill",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "£${"%,.2f".format(bill.amount)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Due: ${formatter.format(bill.dueDate)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            StatusChip(
                text = statusText,
                containerColor = containerColor,
                contentColor = contentColor
            )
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
    return this.lowercase().replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(java.util.Locale.UK) else it.toString()
    }
}
