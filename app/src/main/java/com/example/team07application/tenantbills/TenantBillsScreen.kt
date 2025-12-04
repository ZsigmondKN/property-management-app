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
import androidx.compose.foundation.layout.Arrangement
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
import com.example.team07application.tenantbills.TenantViewModel
import androidx.compose.foundation.layout.height
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.ui.graphics.Color
import java.time.Instant.now
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit




@Composable
fun TenantBillsScreen(innerPadding: PaddingValues, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current

    val tenantsViewModel = viewModel<TenantViewModel>()
    val tenantsWithTenantBills = tenantsViewModel.tenantsWithTenantBills.value

    TenantList(
        tenantWithTenantBills = tenantsWithTenantBills,
        modifier = modifier.padding(innerPadding),
        context
    )

}



@Composable
fun TenantList(tenantWithTenantBills: List<TenantWithTenantBills>, modifier: Modifier = Modifier, context: Context){
    LazyColumn(modifier = modifier) {
        if (tenantWithTenantBills.isEmpty()) {
            item {
                Text(text = "No tenants with bills found", modifier = Modifier.padding(16.dp))
            }
        } else {
            items(tenantWithTenantBills) { twb ->
                TenantCard(twb, context)
            }
        }
    }
}

@Composable
fun TenantCard(twb: TenantWithTenantBills, context: Context){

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
                                if (calculations.second > 0) {
                                    Button(
                                        onClick = {
                                            SendEmail(
                                                "Bill Reminder",
                                                context,
                                                twb,
                                                calculations.second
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
                                if (calculations.first > 0){
                                    Button(
                                        onClick = {SendEmail("Bill Overdue!", context, twb, calculations.first)},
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
}

fun DateFormat(date: Instant?): String {
    val formatTime = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
    val changeFormat = date
        ?.atZone(ZoneId.systemDefault())
        ?.toLocalDate()
        ?.format(formatTime)
    return changeFormat.toString()
}

fun CalculateDays(date: Instant?): Long {
    val dateLocal = date
        ?.atZone(ZoneId.systemDefault())
        ?.toLocalDateTime()
    val nowLocal = Instant.now()
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime()
    val days = ChronoUnit.DAYS.between(dateLocal, nowLocal)
    return days
}
fun SendEmail(text: String, context: Context, twb: TenantWithTenantBills, billCount: Int){
    var content = ""
    var count = 1
    if(text == "Bill Reminder") {
        content = "You have $billCount upcoming unpaid bill(s)\n\n"
        twb.tenantBills.forEach { bill ->
            content += "$count: The Due date is ${DateFormat(bill.dueDate)} \n" +
                    "Amount owed: £${bill.amount}\n\n"
            count++
        }
    }
    else if(text == "Bill Overdue") {
        content = "You have $billCount bill(s) in arrears, please pay ASAP!\n\n"
        twb.tenantBills.forEach { bill ->
            val days = CalculateDays(bill.dueDate)
            content += "$count: The Bill is $days days late\n Amount owed: £${bill.amount}\n\n"
            count++

        }
    }

    val intent = Intent(Intent.ACTION_SENDTO).apply{
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(twb.tenant.email))
        putExtra(Intent.EXTRA_SUBJECT, text)
        putExtra(Intent.EXTRA_TEXT, content)
    }
    context.startActivity(intent)
}

