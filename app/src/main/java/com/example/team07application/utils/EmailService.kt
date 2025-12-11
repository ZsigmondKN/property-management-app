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
              billCount: Int, address: String?, utilityType: List<String?>){
    var content = ""
    var subject = "$text For $address: "
    var count = 0
    val today = java.time.LocalDate.now()
    val zoneId = ZoneId.systemDefault()
    if(text == "Due Bills Reminder") {
        val upcomingBills = twb.tenantBills.filter{
            !it.isPaid && it.dueDate != null &&
                    it.dueDate.atZone(zoneId).toLocalDate().isAfter(today)
        }
        content = "You have $billCount upcoming unpaid bill(s)\n\n"
        upcomingBills.forEach { bill ->
            content += "${utilityType[count]}: The Due date is ${DateFormat(bill.dueDate)} \n" +
                    "Amount Due: £${bill.amount}\n\n"
            subject += "${utilityType[count]} "
            count++
        }
    }
    else if(text == "Late Bills") {
        val overdueBills = twb.tenantBills.filter {
            !it.isPaid && it.dueDate != null &&
                    it.dueDate.atZone(zoneId).toLocalDate().isBefore(today)
        }
        content = "You have $billCount bill(s) in arrears, please pay ASAP!\n\n"
        overdueBills.forEach { bill ->
            val days = CalculateDays(bill.dueDate)
            content += "${utilityType[count]}: The Bill is $days days late\n\n Amount Due: £${bill.amount}\n\n"
            subject += "${utilityType[count]} "
            count++

        }
    }

    content += "\n\n Bank details:\n Name: Jackson Daniel \n Sort code: 00-00-00\n Account Number: 00000000\n\n" +
               "Contact me at: landlord124@gmail.com"

    val intent = Intent(Intent.ACTION_SENDTO).apply{
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(twb.tenant.email))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, content)
    }
    context.startActivity(intent)
}