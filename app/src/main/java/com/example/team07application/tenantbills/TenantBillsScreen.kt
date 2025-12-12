package com.example.team07application.tenantbills
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.team07application.LocalNavigator
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Card
import androidx.compose.ui.text.font.FontWeight
import com.example.team07application.relational.bill.TenantWithTenantBills
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.ZoneId
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.team07application.utilitybills.capitalise
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import com.example.team07application.utils.SendEmail
import kotlinx.coroutines.coroutineScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import android.util.Log


@Composable
fun TenantBillsScreen(innerPadding: PaddingValues, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val tenantsViewModel = viewModel<TenantViewModel>()
    val tenantsState = tenantsViewModel.tenantsState
    val searchQuery = tenantsViewModel.searchQuery
    val currentFilter = tenantsViewModel.currentFilter
    val currentSort = tenantsViewModel.currentSort

    LaunchedEffect(Unit) {
        TenantViewModelHolder.register(tenantsViewModel)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        TenantList(
            tenantWithTenantBills = tenantsState.filteredTenants,
            searchQuery = searchQuery,
            onSearchChange = { tenantsViewModel.onSearch(it) },
            currentFilter = currentFilter,
            onFilterChange = { tenantsViewModel.onFilter(it) },
            currentSort = currentSort,
            onSortChange = { tenantsViewModel.onSort(it) },
            context = context,
            tenantsViewModel = tenantsViewModel
        )
    }


}



@Composable
fun TenantList(tenantWithTenantBills: List<TenantWithTenantBills>,
               searchQuery: String,
               onSearchChange: (String) -> Unit,
               currentFilter: TenantsFilter,
               onFilterChange: (TenantsFilter) -> Unit,
               currentSort: TenantSort,
               onSortChange: (TenantSort) -> Unit,
               modifier: Modifier = Modifier,
               context: Context,
               tenantsViewModel: TenantViewModel){
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)){
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search tenants...") },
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
                    TenantSort.entries.forEach { sortType ->
                        DropdownMenuItem(
                            text = { Text(sortType.name.capitalise()) },
                            onClick = { onSortChange(sortType); expanded = false }
                        )
                    }
                }
            }
        }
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
            TenantsFilter.entries.forEach { filter ->
                Tab(
                    selected = currentFilter == filter,
                    onClick = { onFilterChange(filter) },
                    text = { Text(filter.name.capitalise()) }
                )
            }
        }
        LazyColumn(modifier = modifier) {
            if (tenantWithTenantBills.isEmpty()) {
                item {
                    Text(text = "No tenants with bills found", modifier = Modifier.padding(16.dp))
                }
            } else {
                items(tenantWithTenantBills) { twb ->
                    TenantCard(twb,tenantsViewModel, context)
                }
            }
        }
    }
}

@Composable
fun TenantCard(twb: TenantWithTenantBills, tenantsViewModel: TenantViewModel, context: Context) {
    if (twb.tenantBills.isNotEmpty()) {
        val unpaidCount = twb.tenantBills.count { !it.isPaid }
        val paidCount = twb.tenantBills.count { it.isPaid }
        val address = loadInAddress(tenantsViewModel, twb)
        var addressText = ""
        val totalCount = twb.tenantBills.size
        val calculations = remember(twb) {
            val today = java.time.LocalDate.now()
            val zoneId = ZoneId.systemDefault()
            val overdueBills = twb.tenantBills.filter {
                !it.isPaid && it.dueDate != null &&
                        it.dueDate.atZone(zoneId).toLocalDate().isBefore(today)
            }
            val overdueCalc = overdueBills.count()

            val upcomingCalc = twb.tenantBills.count {
                !it.isPaid && it.dueDate != null &&
                        it.dueDate.atZone(zoneId).toLocalDate().isAfter(today)
            }

            Pair(overdueCalc, upcomingCalc)
        }
        val today = java.time.LocalDate.now()
        val zoneId = ZoneId.systemDefault()
        LaunchedEffect(twb.tenant.id) {
            val overdueBills = twb.tenantBills.filter {
                !it.isPaid && it.dueDate != null &&
                        it.dueDate.atZone(zoneId).toLocalDate().isBefore(today)
            }
            val upcomingBills = twb.tenantBills.filter {
                !it.isPaid && it.dueDate != null &&
                        it.dueDate.atZone(zoneId).toLocalDate().isAfter(today)
            }
            tenantsViewModel.loadUtilityType(overdueBills, twb.tenant.id, "Overdue")
            tenantsViewModel.loadUtilityType(upcomingBills, twb.tenant.id, "Upcoming")
        }



        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)

        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,

                    ) {
                    Text(
                        text = twb.tenant.name,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (address != null){
                        addressText = address
                    }
                    Text(
                        text = addressText,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(40),

                        ) {
                        Text(
                            text = "Total Bills: $totalCount",
                            modifier = Modifier.padding(8.dp),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,

                            )
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Row(modifier = Modifier.padding(8.dp)) {

                        Column {
                            Row(
                                modifier = Modifier.padding(4.dp).height(IntrinsicSize.Min),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Due Bills: ${calculations.second}",
                                    modifier = Modifier.padding(4.dp),
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                VerticalDivider(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .width(1.dp)
                                        .padding(horizontal = 5.dp, vertical = 0.dp),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                )


                                val buttonEnabled = calculations.second > 0

                                Button(
                                    onClick = {
                                        SendEmail(
                                            "Due Bills Reminder",
                                            context,
                                            twb,
                                            calculations.second,
                                            address,
                                            loadInUtilityTypes(
                                                tenantsViewModel, twb,
                                                "Due"
                                            )
                                        )
                                    },
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        horizontal = 4.dp,
                                        vertical = 0.dp
                                    ),
                                    enabled = buttonEnabled
                                )
                                {
                                    Icon(
                                        Icons.Filled.Mail, contentDescription = "Mail",
                                        modifier = Modifier.size(ButtonDefaults.IconSize)
                                    )
                                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))

                                    Text("Due Bills Reminder")
                                }
                            }
                            Row(
                                modifier = Modifier.padding(4.dp).height(IntrinsicSize.Min),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Late Bills: ${calculations.first}",
                                    modifier = Modifier.padding(4.dp),
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                VerticalDivider(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .width(1.dp)
                                        .padding(horizontal = 2.dp, vertical = 0.dp),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                )


                                val buttonEnabled = calculations.first > 0


                                Button(
                                    onClick = {
                                        SendEmail(
                                            "Late Bills",
                                            context,
                                            twb,
                                            calculations.first,
                                            address,
                                            loadInUtilityTypes(tenantsViewModel, twb, "Late")
                                        )
                                    },
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        horizontal = 4.dp,
                                        vertical = 0.dp
                                    ),
                                    enabled = buttonEnabled
                                )
                                {
                                    Icon(
                                        Icons.Filled.Mail, contentDescription = "Mail",
                                        modifier = Modifier.size(ButtonDefaults.IconSize)
                                    )
                                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))

                                    Text("Late Bills Reminder")
                                }
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
    }
}


fun loadInAddress(tenantsViewModel: TenantViewModel, twb: TenantWithTenantBills): String?{
    tenantsViewModel.tenantWithProperty.value.forEach { (id ,propertyAddress) ->
        if(twb.tenant.id == id)
            return propertyAddress
    }
    return "Address not found"
}

fun loadInUtilityTypes(tenantsViewModel: TenantViewModel, twb: TenantWithTenantBills, billType: String): List<String?>{
    if(billType == "Late") {
        tenantsViewModel.tenantWithOverdueBills.value.forEach { (id, utilityTypes) ->
            if (twb.tenant.id == id)
                return utilityTypes
        }
    }
    else
        tenantsViewModel.tenantWithUpcomingBills.value.forEach { (id, utilityTypes) ->
            if (twb.tenant.id == id)
                return utilityTypes
        }
    return emptyList()
}




