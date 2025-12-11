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
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import com.example.team07application.utils.SendEmail
import kotlinx.coroutines.coroutineScope


@Composable
fun TenantBillsScreen(innerPadding: PaddingValues, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current

    val tenantsViewModel = viewModel<TenantViewModel>()
    val tenantsWithTenantBills = tenantsViewModel.tenantsWithTenantBills.value

    TenantList(
        tenantWithTenantBills = tenantsWithTenantBills,
        tenantsViewModel = tenantsViewModel,
        modifier = modifier.padding(innerPadding),
        context
    )

}



@Composable
fun TenantList(tenantWithTenantBills: List<TenantWithTenantBills>, tenantsViewModel : TenantViewModel,
               modifier: Modifier = Modifier, context: Context){
    LazyColumn(modifier = modifier) {
        if (tenantWithTenantBills.isEmpty()) {
            item {
                Text(text = "No tenants with bills found", modifier = Modifier.padding(16.dp))
            }
        } else {
            items(tenantWithTenantBills) { twb ->
                TenantCard(twb, tenantsViewModel, context)
            }
        }
    }
}

@Composable
fun TenantCard(twb: TenantWithTenantBills, tenantsViewModel: TenantViewModel, context: Context){
    var address: String? = null
    if (twb.tenantBills.isNotEmpty()) {
        val unpaidCount = twb.tenantBills.count { !it.isPaid }
        val paidCount = twb.tenantBills.count { it.isPaid }
        val totalCount = twb.tenantBills.size
        val calculations = remember(twb) {
            val today = java.time.LocalDate.now()
            val zoneId = ZoneId.systemDefault()
            val overdueBills = twb.tenantBills.filter{
                !it.isPaid && it.dueDate != null &&
                        it.dueDate.atZone(zoneId).toLocalDate().isBefore(today)
            }
            val overdueCalc = overdueBills.count()

            val upcomingCalc = twb.tenantBills.count{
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
            val upcomingBills = twb.tenantBills.filter{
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
                            Row(
                                modifier = Modifier.padding(0.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                address = loadInAddress(tenantsViewModel, twb)
                                if (calculations.second > 0) {
                                    Button(
                                        onClick = {
                                            SendEmail(
                                                "Bill Reminder",
                                                context,
                                                twb,
                                                calculations.second,
                                                address,
                                                loadInUtilityTypes(tenantsViewModel, twb,
                                                    "Upcoming")
                                            )

                                        },
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(
                                            horizontal = 8.dp,
                                            vertical = 0.dp
                                        )
                                    )
                                    {
                                        Icon(
                                            Icons.Filled.Mail,
                                            contentDescription = "Mail",
                                            modifier = Modifier.size(ButtonDefaults.IconSize)
                                        )
                                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                                        Text("Send Upcoming Bills Reminder")
                                    }
                                }
                                }
                            }
                            Row(
                                modifier = Modifier.padding(0.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                address = loadInAddress(tenantsViewModel, twb)
                                if (calculations.first > 0){
                                    Button(
                                        onClick = {
                                            SendEmail("Bill Overdue", context, twb,
                                                calculations.first, address,
                                                loadInUtilityTypes(tenantsViewModel, twb, "Overdue"))
                                                  },
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp))
                                    {
                                        Icon(
                                            Icons.Filled.Mail,    contentDescription = "Mail",
                                            modifier = Modifier.size(ButtonDefaults.IconSize))
                                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))

                                        Text("Send Overdue Bills Reminder")}
                                }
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


fun loadInAddress(tenantsViewModel: TenantViewModel, twb: TenantWithTenantBills): String?{
    tenantsViewModel.tenantWithProperty.value.forEach { (id ,propertyAddress) ->
        if(twb.tenant.id == id)
            return propertyAddress
    }
    return "Address not found"
}

fun loadInUtilityTypes(tenantsViewModel: TenantViewModel, twb: TenantWithTenantBills, billType: String): List<String?>{
    if(billType == "Overdue") {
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



