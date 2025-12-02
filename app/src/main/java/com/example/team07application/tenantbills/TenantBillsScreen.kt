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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.AndroidViewModel
import com.example.team07application.relational.bill.TenantWithTenantBills
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel
import android.content.Intent
import android.content.Context
import android.net.Uri
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults.contentPadding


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
        modifier = modifier,
        innerPadding = innerPadding,
        context
    )
    var email by remember {mutableStateOf("")}
    var subject by remember {mutableStateOf("")}
    var content by remember {mutableStateOf("")}

}

@Composable
fun TenantList(tenantWithTenantBills: List<TenantWithTenantBills>, modifier: Modifier = Modifier, innerPadding: PaddingValues,
                context: Context){
    if (tenantWithTenantBills.isEmpty()) {
                Text(modifier = Modifier.padding(innerPadding),
                    text = "No tenant bills")
        }
        else {
            Column(
                    modifier = modifier
                        .fillMaxSize()
                        .background(color = MaterialTheme.colorScheme.background)
                ) {
                    tenantWithTenantBills.forEach { tenantWithBills ->
                        TenantDetails(tenantWithBills, innerPadding, context)
                    }
                }
        }

//        } else {
//            items(tenantWithTenantBills) { pwt ->
//                Card(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(20.dp, 10.dp),
//                    contentPadding = PaddingValues(horizontal = 16.dp),
//                    shape = RoundedCornerShape(16.dp),
//                    contentAlignment = TODO(),
//                    propagateMinConstraints = TODO(),
//                ) {
//                    Column(modifier = Modifier.padding(16.dp)) {
//                        Text(text = pwt.property.address)
//
//                        if (pwt.tenants.isEmpty()) {
//                            Text(text = "No tenants", modifier = Modifier.padding(top = 4.dp))
//                        } else {
//                            // list tenant names under the property
//                            pwt.tenants.forEach { tenant ->
//                                Text(
//                                    text = "- ${tenant.name}",
//                                    modifier = Modifier.padding(start = 8.dp, top = 2.dp)
//                                )
//                            }
//                        }
//                    }
//                }
//                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
//            }
//        }


}

@Composable
fun TenantDetails(tenantWithTenantBills: TenantWithTenantBills, innerPadding: PaddingValues, context: Context){
    Text(modifier = Modifier.padding(innerPadding) ,text = tenantWithTenantBills.tenant.name)
    Button(//TODO Should be a button for each bill rather than each tenant?
        onClick = {
            val intent = Intent(Intent.ACTION_SENDTO).apply{
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(tenantWithTenantBills.tenant.email ?: ""))
                putExtra(Intent.EXTRA_SUBJECT, "Reminder")//TODO Make two buttons where it has different content for overdue or a reminder
                putExtra(Intent.EXTRA_TEXT,  "Content")//TODO Match the bill details
            }
            if(intent.resolveActivity(context.packageManager) == null){
                context.startActivity(intent)
            }},
        contentPadding = ButtonDefaults.ButtonWithIconContentPadding
    ){
        Text("Reminder")
    }
    // TODO: Still need to display the bills
}