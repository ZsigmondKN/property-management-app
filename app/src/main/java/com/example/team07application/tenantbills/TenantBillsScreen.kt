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
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.AndroidViewModel
import com.example.team07application.relational.bill.TenantWithTenantBills
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.Instant
import androidx.compose.foundation.layout.height
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.ui.graphics.Color
import java.time.Instant.now
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit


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
            items(tenantWithTenantBills) { pwt ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp, 10.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        Text(
                            text = pwt.tenant.name,
                            fontWeight = FontWeight.Bold
                        )

                        if (pwt.tenantBills.isNotEmpty()) {

                            val unpaidCount = pwt.tenantBills.count { !it.isPaid }
                            val paidCount = pwt.tenantBills.count { it.isPaid }
                            val totalCount = pwt.tenantBills.size
                            val now: Instant = Instant.now()
                            var upcomingBills: Int = 0
                            var overdueBills: Int = 0
                            pwt.tenantBills.forEach { bill ->
                                if(!bill.isPaid) {
                                    if (bill.dueDate > now) {
                                        upcomingBills += 1
                                    } else {
                                        overdueBills += 1
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .padding(top = 12.dp)
                            ) {
                                Row(modifier = Modifier.padding(8.dp)) {

                                    Column {
                                        Text(
                                            text = "Total Bills: $totalCount",
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                        Text(
                                            text = "Unpaid Bills: $unpaidCount",
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                        Row(
                                            modifier = Modifier.padding(0.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Text(
                                                text = "Upcoming Bills: $upcomingBills",
                                                modifier = Modifier.padding(bottom = 4.dp)
                                            )
                                            if (upcomingBills > 0){
                                                Button(
                                                    onClick = {SendEmail("Bill Reminder", context, pwt, upcomingBills)},
                                                    modifier = Modifier.height(32.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp))
                                                {
                                                    Icon(
                                                        Icons.AutoMirrored.Filled.Send,    contentDescription = "Localised Description",
                                                        modifier = Modifier.size(ButtonDefaults.IconSize))
                                                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                                                    Text("Send Reminder") }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.padding(0.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Text(
                                                text = "Overdue Bills: $overdueBills",
                                                modifier = Modifier.padding(bottom = 4.dp)
                                            )
                                            if (overdueBills > 0){
                                                Button(
                                                    onClick = {SendEmail("Bill Overdue", context, pwt, overdueBills)},
                                                    modifier = Modifier.height(32.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp))
                                                {
                                                 Icon(
                                                     Icons.AutoMirrored.Filled.Send,    contentDescription = "Localised Description",
                                                     modifier = Modifier.size(ButtonDefaults.IconSize))
                                                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))

                                                    Text("Send Overdue")}
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "No bills assigned",
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }
        }
    }
}

fun DateFormat(date: Instant): String {
    val formatTime = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
    val changeFormat = date
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .format(formatTime)
    return changeFormat.toString()
}

fun CalculateDays(date: Instant): Long {
    val dateLocal = date
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime()
    val nowLocal = Instant.now()
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime()
    val days = ChronoUnit.DAYS.between(dateLocal, nowLocal)
    return days
}
fun SendEmail(text: String, context: Context, pwt: TenantWithTenantBills, billCount: Int){
    var content = ""
    var count = 1
    if(text == "Bill Reminder") {
        content = "You have $billCount upcoming unpaid bill\n\n"
        pwt.tenantBills.forEach { bill ->
            content += "$count: Due date is ${DateFormat(bill.dueDate)} \n" +
                    "Amount owed: £${bill.amount}\n\n"
            count++
        }
    }
    else if(text == "Bill Overdue") {
        content = "You have $billCount bills in arrears, please pay ASAP\n\n"
        pwt.tenantBills.forEach { bill ->
            val days = CalculateDays(bill.dueDate)
            content += "$count: Bill is $days days late\n Amount owed: £${bill.amount}\n\n"

        }
    }

    val intent = Intent(Intent.ACTION_SENDTO).apply{
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(pwt.tenant.email))
        putExtra(Intent.EXTRA_SUBJECT, text)
        putExtra(Intent.EXTRA_TEXT, content)
    }
    context.startActivity(intent)
}