package com.example.team07application.notifications

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.team07application.R

class UtilityReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : Worker(appContext, params) {

    override fun doWork(): Result {
        UtilityNotif.ensureChannel(applicationContext)

        val notifId = inputData.getInt("notifId", 0)
        val title = inputData.getString("title") ?: "Utility reminder"
        val text = inputData.getString("text") ?: "Your utility bill reminder"

        val notification = NotificationCompat.Builder(applicationContext, UtilityNotif.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(notifId, notification)
        return Result.success()
    }
}