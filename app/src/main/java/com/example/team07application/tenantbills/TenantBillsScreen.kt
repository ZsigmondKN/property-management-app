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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.team07application.AppDatabase
import com.example.team07application.LocalNavigator
import android.app.Application
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Card
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.AndroidViewModel
import com.example.team07application.relational.bill.TenantWithTenantBills
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.team07application.tenantbills.data.TenantBill
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface




class TenantsViewModel(app: Application) : AndroidViewModel(app) {
    private val tenantDao = AppDatabase.getDatabase(app.applicationContext).tenantDao()

    var tenantsWithTenantBills = mutableStateOf<List<TenantWithTenantBills>>(emptyList())
        private set

    init {
        loadTenants()
    }

    private fun loadTenants() {
        viewModelScope.launch {
            val tens = tenantDao.getTenantsWithBills()
            Log.i("TENANTS", tens.toString())
            tenantsWithTenantBills.value = tens
        }
    }
}

@Composable
fun TenantBillsScreen(innerPadding: PaddingValues, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current

    val tenantsViewModel = viewModel<TenantsViewModel>()
    val tenantsWithTenantBills = tenantsViewModel.tenantsWithTenantBills.value

    TenantList(
        tenantWithTenantBills = tenantsWithTenantBills,
        modifier = modifier.padding(innerPadding)
    )

}



@Composable
fun TenantList(tenantWithTenantBills: List<TenantWithTenantBills>, modifier: Modifier = Modifier){
    LazyColumn(modifier = modifier) {
        if (tenantWithTenantBills.isEmpty()) {
            item {
                Text(text = "No tenants with bills found", modifier = Modifier.padding(16.dp))
            }
        } else {
            items(tenantWithTenantBills) { twb ->
                TenantCard(twb)
            }
        }
    }
}

@Composable
fun TenantCard(twb: TenantWithTenantBills){

    if (twb.tenantBills.isNotEmpty()) {
        val unpaidCount = twb.tenantBills.count { !it.isPaid }
        val paidCount = twb.tenantBills.count { it.isPaid }
        val totalCount = twb.tenantBills.size
        val calculations = remember(twb) {
            val today = java.time.LocalDate.now()
            val zoneId = ZoneId.systemDefault()
            val overdueCalc = twb.tenantBills.count{
                !it.isPaid && it.dueDate != null &&
                        it.dueDate.atZone(zoneId).toLocalDate().isBefore(today)
            }
            val upcomingCalc = twb.tenantBills.count{
                !it.isPaid && it.dueDate != null &&
                        it.dueDate.atZone(zoneId).toLocalDate().isAfter(today)
            }

            Pair(overdueCalc, upcomingCalc)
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

                Text(
                    text = twb.tenant.name,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Row(modifier = Modifier.padding(8.dp)) {

                        Column {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(25),
                                modifier = Modifier.padding(4.dp)
                            ) {
                                Text(
                                    text = "Total Bills: $totalCount",
                                    modifier = Modifier.padding(4.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,

                                    )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(25),
                                modifier = Modifier.padding(4.dp)
                            ) {
                                Text(
                                    text = "Unpaid Bills: $unpaidCount",
                                    modifier = Modifier.padding(4.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(25),
                                modifier = Modifier.padding(4.dp)
                            ) {
                                Text(
                                    text = "Upcoming Bills: ${calculations.second}",
                                    modifier = Modifier.padding(4.dp),
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(25),
                                modifier = Modifier.padding(4.dp)
                            ) {
                                Text(
                                    text = "Overdue Bills: ${calculations.first}",
                                    modifier = Modifier.padding(4.dp),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(25),
                                modifier = Modifier.padding(4.dp)
                            ) {
                                Text(
                                    text = "Paid Bills: $paidCount",
                                    modifier = Modifier.padding(4.dp),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
    }
}

