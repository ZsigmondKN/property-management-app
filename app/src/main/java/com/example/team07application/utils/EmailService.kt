package com.example.team07application.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.team07application.relational.bill.TenantWithTenantBills
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit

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
fun SendEmail(text: String, context: Context, twb: TenantWithTenantBills,
              billCount: Int, address: String?){
    var content = ""
    var count = 0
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
        putExtra(Intent.EXTRA_SUBJECT, address)
        putExtra(Intent.EXTRA_TEXT, content)
    }
    context.startActivity(intent)
}