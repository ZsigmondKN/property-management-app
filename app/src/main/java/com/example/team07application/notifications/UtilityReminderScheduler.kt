package com.example.team07application.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object UtilityReminderScheduler {
    fun schedule(
        context: Context,
        utilityBillId: Long,
        remindAtMillis: Long,
        title: String,
        text: String
    ) {
        val delayMs = remindAtMillis - System.currentTimeMillis()
        if (delayMs <= 0) return

        val data = workDataOf(
            "notifId" to utilityBillId.toInt(),
            "title" to title,
            "text" to text
        )

        val request = OneTimeWorkRequestBuilder<UtilityReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "utility_reminder_$utilityBillId",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel(context: Context, utilityBillId: Long) {
        WorkManager.getInstance(context)
            .cancelUniqueWork("utility_reminder_$utilityBillId")
    }
}